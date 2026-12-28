package app.larova.feature.card.edit

import app.larova.core.domain.model.CardPayload
import app.larova.core.domain.model.CardType
import app.larova.core.domain.model.CheckItem
import app.larova.core.domain.model.PhoneEntry
import app.larova.core.domain.model.Step
import app.larova.core.domain.model.parseUuidOrNull
import app.larova.core.domain.model.reshapedToMatch
import app.larova.core.domain.usecase.Tile

/**
 * Which lines a tile has, decided once for every language it is written in.
 *
 * Storing a tile drops the lines nobody filled in, and each language used to do that by looking at
 * itself. The languages then disagreed about how many lines there were, always silently: a row
 * added in German was empty in Turkish, so the Turkish came out one short and every row below the
 * new one moved up a place — a name beside somebody else's number. And a Turkish list with a gap
 * in it no longer matched the German one, so saving it put the German words over all of it.
 *
 * So the lines are counted here, as positions in the form, and every language keeps the same ones
 * whether or not it has written anything there yet. What is *on* a line that is not words — a
 * number, a picture, a tick — is always the tile's own.
 *
 * Built from the form as it is about to be saved, the tile as it was stored, the [others] it is not
 * showing, and the shape changes made since ([edits]).
 */
internal class SharedShape(
    private val form: EditUiState,
    private val stored: Tile,
    others: List<CardPayload>,
    private val edits: List<(EditUiState) -> EditUiState>,
) {

    private val own = replayed(stored.payload)

    private val lines: List<Int> = keptLines(others.map { replayed(it) })

    /** The tile's own text as it has to be stored, before any other language is fitted to it. */
    val original: CardPayload = when {
        !form.translating -> form.titledFirst(lines).keeping(lines)
        // Nothing about the tile itself changes when only the words of one language did.
        edits.isEmpty() -> stored.payload
        else -> own.keeping(lines)
    }

    /** A language the form is not showing, brought to the tile's shape with its own words. */
    fun fitted(words: CardPayload): CardPayload =
        reshapedToMatch(replayed(words).keeping(lines), original)

    /** The language the form is showing. */
    fun formWords(): CardPayload =
        reshapedToMatch(form.titledFirst(lines).keeping(lines), original)

    private fun replayed(payload: CardPayload): EditUiState =
        edits.fold(Tile(stored.card, payload).toEditState()) { state, edit -> edit(state) }

    private fun keptLines(others: List<EditUiState>): List<Int> {
        val written = others.flatMapTo(mutableSetOf()) { it.writtenLines() }
        val kept = when {
            form.translating && edits.isEmpty() -> form.lineIndices().toSet()
            form.translating -> form.filledLines() + form.writtenLines() + own.filledLines() + written
            // A line emptied here was taken out here, and goes everywhere. One that was already
            // empty when the tile was opened is a line somebody added while writing another
            // language: it is the original that is behind, and dropping it would lose their words.
            else -> form.filledLines() + (written - own.filledLines())
        }
        return kept.sorted()
    }
}

/**
 * The tile's own title in place of a name nobody typed, for the first person only.
 *
 * Only for the text on the form, whose title is in the same language. Any other language would get
 * the original's title as the name of a person, so there the name stays empty.
 */
private fun EditUiState.titledFirst(lines: List<Int>): EditUiState {
    val first = lines.firstOrNull() ?: return this
    if (type != CardType.PHONE || contacts.getOrNull(first)?.name?.isBlank() != true) return this
    return copy(
        contacts = contacts.mapIndexed { index, contact ->
            if (index == first) contact.copy(name = title) else contact
        },
    )
}

/** Every line on the form, empty ones included. */
internal fun EditUiState.everyLine(): CardPayload = keeping(lineIndices().toList())

private fun EditUiState.lineIndices(): IntRange = when (type) {
    CardType.GUIDE -> steps.indices
    CardType.CHECKLIST -> items.indices
    CardType.TABLE -> rows.indices
    CardType.PHONE -> contacts.indices
    else -> IntRange.EMPTY
}

/** The lines this type would store. A picture is enough for a step; a person needs a number. */
private fun EditUiState.filledLines(): Set<Int> = when (type) {
    CardType.GUIDE -> writtenLines() + steps.indices.filter { steps[it].mediaId != null }
    CardType.PHONE -> contacts.indices.filter { contacts[it].number.isNotBlank() }.toSet()
    else -> writtenLines()
}

/**
 * The lines with words on them.
 *
 * None for a call tile. A name with nothing to dial is not a line in any language, and a number
 * cannot be typed while translating, so a translation never has a say in who is on the tile.
 */
private fun EditUiState.writtenLines(): Set<Int> = when (type) {
    CardType.GUIDE -> steps.indices.filter { steps[it].text.isNotBlank() }
    CardType.CHECKLIST -> items.indices.filter { items[it].text.isNotBlank() }
    CardType.TABLE -> rows.indices.filter { row -> rows[row].any { it.isNotBlank() } }
    else -> emptyList()
}.toSet()

/**
 * This form as content, holding exactly [lines] — empty where this language has nothing yet.
 *
 * Types without lines are stored as they always were.
 */
private fun EditUiState.keeping(lines: List<Int>): CardPayload = when (type) {
    CardType.GUIDE -> CardPayload.Guide(
        steps = lines.map { steps.getOrNull(it) ?: StepDraft() }
            .map { Step(text = it.text.trim(), mediaId = parseUuidOrNull(it.mediaId)) },
    )

    CardType.CHECKLIST -> CardPayload.Checklist(
        items = lines.map { items.getOrNull(it) ?: CheckItem("") }.map { it.copy(text = it.text.trim()) },
        resetDaily = resetDaily,
    )

    CardType.TABLE -> CardPayload.Table(
        columns = columns.map { it.trim() },
        rows = lines.map { line ->
            val row = rows.getOrNull(line).orEmpty()
            List(columns.size) { row.getOrNull(it).orEmpty().trim() }
        },
    )

    CardType.PHONE -> callTile(lines.map { contacts.getOrNull(it) ?: ContactDraft() })

    else -> toPayload()
}

/**
 * The people on a call tile, with the first one written into the flat fields as well.
 *
 * `phoneOf` does the same and drops anybody without a number, which is right for a tile being
 * stored and wrong here: a person added a moment ago has no number yet in the other languages, and
 * they are exactly who must not go missing from the middle of the list.
 */
private fun callTile(people: List<ContactDraft>): CardPayload.Phone {
    val entries = people.map { draft ->
        PhoneEntry(
            displayName = draft.name.trim(),
            number = draft.number.trim(),
            relation = draft.relation.trim().takeIf { it.isNotEmpty() },
            inHelpSheet = draft.inHelpSheet,
        )
    }
    val first = entries.firstOrNull() ?: PhoneEntry()
    return CardPayload.Phone(
        displayName = first.displayName,
        number = first.number,
        relation = first.relation,
        inHelpSheet = first.inHelpSheet,
        contacts = entries,
    )
}
