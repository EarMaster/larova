package app.larova.feature.card.edit

import app.larova.core.domain.model.Card
import app.larova.core.domain.model.CardPayload
import app.larova.core.domain.model.CardPayloadCodec
import app.larova.core.domain.model.CardText
import app.larova.core.domain.model.CheckItem
import app.larova.core.domain.model.PhoneEntry
import app.larova.core.domain.model.cardType
import app.larova.core.domain.model.phoneOf
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/**
 * What saving a tile does to the languages that are not on screen.
 *
 * Run through the editor itself rather than against the function underneath, because every one of
 * these went wrong *between* the pieces: each language was stored correctly by its own rules, and
 * the rules disagreed about which lines there were. All of it was silent, and all of it was only
 * visible to somebody reading the tile in the language the parent was not looking at.
 */
@OptIn(ExperimentalUuidApi::class, ExperimentalCoroutinesApi::class)
class EditTranslatedTileTest {

    private val cards = MemoryCards()
    private val texts = MemoryTexts()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    // ---- What is not words comes from the tile, always.

    @Test
    fun aCorrectedPhoneNumberReachesTheTranslation() {
        val editor = editing(phone("1" to "Mama", "2" to "Arzt"), phone("1" to "Anne", "2" to "Doktor"))

        editor.onContactChange(1, ContactDraft(name = "Arzt", number = "222"))
        editor.onSave()

        assertEquals(listOf("1" to "Anne", "222" to "Doktor"), turkish<CardPayload.Phone>().pairs())
    }

    @Test
    fun aCorrectedAddressReachesTheTranslation() {
        val editor = editing(
            CardPayload.Web(url = "https://old.example", label = "Bus"),
            CardPayload.Web(url = "https://old.example", label = "Otobüs"),
        )

        editor.onWebUrlChange("https://new.example")
        editor.onSave()

        val saved = turkish<CardPayload.Web>()
        assertEquals("https://new.example", saved.url)
        assertEquals("Otobüs", saved.label)
    }

    // ---- A line in one language is the same line in the others.

    @Test
    fun aNewPersonMovedUpDoesNotShiftTheNamesBelow() {
        val editor = editing(phone("1" to "Mama", "2" to "Arzt"), phone("1" to "Anne", "2" to "Doktor"))

        editor.onAddContact()
        editor.onContactChange(2, ContactDraft(name = "Nachbar", number = "3"))
        editor.onMoveContact(2, -1)
        editor.onSave()

        assertEquals(
            listOf("1" to "Anne", "3" to "", "2" to "Doktor"),
            turkish<CardPayload.Phone>().pairs(),
        )
    }

    /** The title stands in for a missing first name, and here it would be a German one. */
    @Test
    fun aNewFirstPersonIsNotNamedAfterTheOriginalsTitle() {
        val editor = editing(phone("1" to "Mama"), phone("1" to "Anne"))

        editor.onAddContact()
        editor.onContactChange(1, ContactDraft(number = "3"))
        editor.onMoveContact(1, -1)
        editor.onSave()

        assertEquals(listOf("3" to "Kachel", "1" to "Mama"), german<CardPayload.Phone>().pairs())
        assertEquals(listOf("3" to "", "1" to "Anne"), turkish<CardPayload.Phone>().pairs())
    }

    @Test
    fun movingAPersonWhileTranslatingMovesThemInTheOriginalToo() {
        val editor = editing(phone("1" to "Mama", "2" to "Arzt"), phone("1" to "Anne", "2" to "Doktor"))

        editor.onEditLanguage("tr")
        editor.onMoveContact(1, -1)
        editor.onSave()

        assertEquals(listOf("2" to "Arzt", "1" to "Mama"), german<CardPayload.Phone>().pairs())
        assertEquals(listOf("2" to "Doktor", "1" to "Anne"), turkish<CardPayload.Phone>().pairs())
    }

    @Test
    fun aNewRowMovedUpDoesNotShiftTheRowsBelow() {
        val editor = editing(
            table(listOf("08:00", "Tropfen"), listOf("20:00", "Saft")),
            table(listOf("08:00", "Damla"), listOf("20:00", "Şurup")),
        )

        editor.onAddRow()
        editor.onCellChange(2, 0, "13:00")
        editor.onMoveRow(2, -1)
        editor.onSave()

        assertEquals(
            listOf(listOf("08:00", "Damla"), listOf("", ""), listOf("20:00", "Şurup")),
            turkish<CardPayload.Table>().rows,
        )
    }

    @Test
    fun aPersonWithoutANumberGoesFromEveryLanguage() {
        val editor = editing(phone("1" to "Mama", "2" to "Arzt"), phone("1" to "Anne", "2" to "Doktor"))

        editor.onContactChange(0, ContactDraft(name = "Mama", number = ""))
        editor.onSave()

        assertEquals(listOf("2" to "Doktor"), turkish<CardPayload.Phone>().pairs())
    }

    @Test
    fun aClearedLineGoesFromEveryLanguage() {
        val editor = editing(list("Zähne", "Anziehen"), list("Dişler", "Giyin"))

        editor.onItemChange(0, "")
        editor.onSave()

        assertEquals(listOf("Giyin"), turkish<CardPayload.Checklist>().words())
    }

    // ---- A line not written yet in one language is not a reason to lose the rest.

    @Test
    fun savingATranslationWithAGapKeepsTheTranslation() {
        val editor = editing(list("Zähne", "Anziehen", "Schuhe"), list("Dişler", "Giyin", ""))

        editor.onEditLanguage("tr")
        editor.onItemChange(0, "Dişlerini fırçala")
        editor.onSave()

        assertEquals(
            listOf("Dişlerini fırçala", "Giyin", ""),
            turkish<CardPayload.Checklist>().words(),
        )
        assertEquals(listOf("Zähne", "Anziehen", "Schuhe"), german<CardPayload.Checklist>().words())
    }

    @Test
    fun aLineAddedInATranslationIsKept() {
        val editor = editing(list("Zähne"), list("Dişler"))

        editor.onEditLanguage("tr")
        editor.onAddItem()
        editor.onItemChange(1, "Ayakkabı")
        editor.onSave()

        assertEquals(listOf("Dişler", "Ayakkabı"), turkish<CardPayload.Checklist>().words())
        assertEquals(listOf("Zähne", ""), german<CardPayload.Checklist>().words())
    }

    @Test
    fun andSurvivesTheNextSaveOfTheOriginal() {
        val editor = editing(list("Zähne", ""), list("Dişler", "Ayakkabı"))

        editor.onItemChange(0, "Zähne putzen")
        editor.onSave()

        assertEquals(listOf("Zähne putzen", ""), german<CardPayload.Checklist>().words())
        assertEquals(listOf("Dişler", "Ayakkabı"), turkish<CardPayload.Checklist>().words())
    }

    @Test
    fun aSaveThatChangesNothingInATranslationDoesNotRewriteIt() {
        val editor = editing(list("Zähne"), list("Dişler"))

        editor.onItemChange(0, "Zähne putzen")
        editor.onSave()

        assertEquals(WRITTEN, texts.all.value.single().updatedAt)
    }

    // ---- The editor, over an in-memory phone.

    private fun editing(original: CardPayload, turkish: CardPayload): EditCardViewModel {
        cards.all.value = listOf(
            Card(
                id = ID,
                boardId = Uuid.random(),
                title = "Kachel",
                icon = "star",
                colorToken = "sage",
                sortIndex = 0,
                type = original.cardType,
                payload = CardPayloadCodec.encode(original),
                updatedAt = WRITTEN,
            ),
        )
        texts.all.value = listOf(
            CardText(
                cardId = ID,
                lang = "tr",
                title = "Kutu",
                payload = CardPayloadCodec.encode(turkish),
                updatedAt = WRITTEN,
            ),
        )
        return editorOf(ID, cards, texts)
    }

    private inline fun <reified T : CardPayload> turkish(): T =
        CardPayloadCodec.decodeOrNull(texts.all.value.single().payload) as T

    private inline fun <reified T : CardPayload> german(): T =
        CardPayloadCodec.decodeOrNull(cards.all.value.single().payload) as T

    private fun phone(vararg people: Pair<String, String>) =
        phoneOf(people.map { (number, name) -> PhoneEntry(displayName = name, number = number) })

    private fun CardPayload.Phone.pairs() = people.map { it.number to it.displayName }

    private fun list(vararg items: String) = CardPayload.Checklist(items.map { CheckItem(it) })

    private fun CardPayload.Checklist.words() = items.map { it.text }

    private fun table(vararg rows: List<String>) =
        CardPayload.Table(columns = listOf("A", "B"), rows = rows.toList())

    private companion object {
        val ID: Uuid = Uuid.parse("11111111-1111-1111-1111-111111111111")
        val WRITTEN: Instant = Instant.parse("2026-03-07T19:00:00Z")
    }
}
