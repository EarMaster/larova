@file:OptIn(ExperimentalUuidApi::class)

package app.larova.feature.card.edit

import app.larova.core.domain.app.AppLanguage
import app.larova.core.domain.app.LanguageOption
import app.larova.core.domain.app.Translators
import app.larova.core.domain.model.Card
import app.larova.core.domain.model.CardText
import app.larova.core.domain.model.Entitlement
import app.larova.core.domain.model.MediaAsset
import app.larova.core.domain.repository.CardRepository
import app.larova.core.domain.repository.CardTextRepository
import app.larova.core.domain.repository.EntitlementRepository
import app.larova.core.domain.repository.MediaRepository
import app.larova.core.domain.repository.PreferencesRepository
import app.larova.core.domain.usecase.AddImage
import app.larova.core.domain.usecase.AddMediaFile
import app.larova.core.domain.usecase.Apps
import app.larova.core.domain.usecase.CanTranslate
import app.larova.core.domain.usecase.CleanUpMedia
import app.larova.core.domain.usecase.ContentLanguage
import app.larova.core.domain.usecase.CreateFolderBoard
import app.larova.core.domain.usecase.DeleteCard
import app.larova.core.domain.usecase.DeleteCardText
import app.larova.core.domain.usecase.FindMediaFile
import app.larova.core.domain.usecase.Folders
import app.larova.core.domain.usecase.IsAppInstalled
import app.larova.core.domain.usecase.LoadImage
import app.larova.core.domain.usecase.Media
import app.larova.core.domain.usecase.ObserveAllCardText
import app.larova.core.domain.usecase.ObserveBoardTiles
import app.larova.core.domain.usecase.ObserveCardText
import app.larova.core.domain.usecase.ObserveLockedTypes
import app.larova.core.domain.usecase.ObserveTile
import app.larova.core.domain.usecase.ObserveTileLanguages
import app.larova.core.domain.usecase.PickableApps
import app.larova.core.domain.usecase.Recording
import app.larova.core.domain.usecase.SaveCard
import app.larova.core.domain.usecase.SaveCardText
import app.larova.core.domain.usecase.TileEditing
import app.larova.core.domain.usecase.Translations
import app.larova.core.domain.usecase.UnlockPrice
import java.lang.reflect.Proxy
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** The editor open on one stored tile. Everything it needs and these tests do not is [unused]. */
internal fun editorOf(cardId: Uuid, cards: MemoryCards, texts: MemoryTexts): EditCardViewModel {
    val media = NoMedia()
    val entitlements = object : EntitlementRepository by unused() {
        override fun observe() = flowOf(Entitlement.BUILD)
    }
    return EditCardViewModel(
        target = EditTarget(cardId = cardId.toString()),
        tile = TileEditing(ObserveTile(cards), SaveCard(cards, unused()), DeleteCard(cards, unused())),
        media = Media(
            AddImage(unused(), media),
            AddMediaFile(unused(), media),
            LoadImage(unused(), media),
            FindMediaFile(media, unused()),
            CleanUpMedia(media, unused()),
        ),
        recording = Recording(unused(), media),
        folders = Folders(CreateFolderBoard(unused()), ObserveBoardTiles(cards)),
        apps = Apps(PickableApps(unused()), IsAppInstalled(unused())),
        translations = translationsOf(cards, texts),
        lockedTypes = ObserveLockedTypes(entitlements),
        unlockPrice = UnlockPrice(entitlements),
    )
}

private fun translationsOf(cards: MemoryCards, texts: MemoryTexts): Translations {
    val chosen = MutableStateFlow<String?>(null)
    val preferences = object : PreferencesRepository by unused() {
        override fun observeContentLanguage(): Flow<String?> = chosen
        override suspend fun setContentLanguage(tag: String?) {
            chosen.value = tag
        }
    }
    val language = object : AppLanguage {
        override val current = "de"
        override fun nameOf(tag: String) = tag
        override fun available() = emptyList<LanguageOption>()
    }
    val translators = object : Translators {
        override suspend fun canTranslate() = false
    }
    return Translations(
        canTranslate = CanTranslate(translators),
        cardText = ObserveCardText(texts),
        allCardText = ObserveAllCardText(texts),
        contentLanguage = ContentLanguage(preferences, language, ObserveTileLanguages(cards, texts)),
        saveCardText = SaveCardText(cards, texts),
        deleteCardText = DeleteCardText(texts),
    )
}

internal class MemoryCards : CardRepository by unused() {
    val all = MutableStateFlow(emptyList<Card>())
    override fun observeAllCards(): Flow<List<Card>> = all
    override suspend fun find(id: Uuid) = all.value.firstOrNull { it.id == id }
    override suspend fun upsert(card: Card) {
        all.value = all.value.filterNot { it.id == card.id } + card
    }
}

internal class MemoryTexts : CardTextRepository by unused() {
    val all = MutableStateFlow(emptyList<CardText>())
    override fun observeAll(): Flow<List<CardText>> = all
    override fun observeForCard(cardId: Uuid) =
        all.map { list -> list.filter { it.cardId == cardId } }
    override suspend fun upsert(text: CardText) {
        all.value = all.value.filterNot { it.cardId == text.cardId && it.lang == text.lang } + text
    }
}

private class NoMedia : MediaRepository by unused() {
    override fun observeAll(): Flow<List<MediaAsset>> = flowOf(emptyList())
    override suspend fun find(id: Uuid): MediaAsset? = null
}

/** A dependency these tests never reach. Throws if one does, rather than answering quietly. */
private inline fun <reified T : Any> unused(): T = Proxy.newProxyInstance(
    T::class.java.classLoader,
    arrayOf(T::class.java),
) { _, method, _ ->
    error("${T::class.java.simpleName}.${method.name} is not part of this test")
} as T
