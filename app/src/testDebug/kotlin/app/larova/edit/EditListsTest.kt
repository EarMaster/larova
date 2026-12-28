package app.larova.edit

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.larova.core.domain.model.CardType
import app.larova.core.ui.theme.LarovaTheme
import app.larova.feature.card.edit.ContactDraft
import app.larova.feature.card.edit.EditCardCallbacks
import app.larova.feature.card.edit.EditCardScreen
import app.larova.feature.card.edit.EditUiState
import app.larova.feature.settings.PinSetupScreen
import app.larova.feature.settings.UnlockScreen
import app.larova.screenshot.noOpEditCallbacks
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Removing and moving the lines of a tile, and what its fields ask of the keyboard.
 *
 * Asserted rather than photographed: a golden shows that there is a bin, and not that pressing it
 * asks before it takes somebody's phone number away.
 */
@RunWith(AndroidJUnit4::class)
class EditListsTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val removed = mutableListOf<Int>()
    private val moves = mutableListOf<Pair<Int, Int>>()

    @Test
    fun removingAPersonAsksAndShowsWhoIsGoing() {
        showPeople()

        press("Remove Person 2")

        assertEquals(emptyList(), removed)
        compose.onNodeWithText("Dr. Weber\n030 998877").assertIsDisplayed()

        compose.onNodeWithText("Remove").performClick()
        assertEquals(listOf(1), removed)
    }

    @Test
    fun cancellingKeepsThePerson() {
        showPeople()

        press("Remove Person 2")
        // The form behind the dialog has a Cancel of its own; the dialog's is the last one.
        compose.onAllNodes(hasText("Cancel")).let { it[it.fetchSemanticsNodes().lastIndex] }.performClick()

        assertEquals(emptyList(), removed)
        compose.onNodeWithText("Dr. Weber\n030 998877").assertDoesNotExist()
    }

    @Test
    fun anEmptyRowGoesWithoutAQuestion() {
        showPeople()

        press("Remove Person 3")

        assertEquals(listOf(2), removed)
    }

    /** The row is empty in this language only; what it says in the others is not on screen. */
    @Test
    fun anEmptyRowInATranslationIsStillAskedAbout() {
        showPeople(editingLanguage = "tr")

        press("Remove Person 3")

        assertEquals(emptyList(), removed)
    }

    @Test
    fun peopleMoveOnePlaceAndStopAtTheEnds() {
        showPeople()

        compose.onNodeWithContentDescription("Move Person 1 up").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Move Person 3 down").assertIsNotEnabled()
        press("Move Person 2 up")
        press("Move Person 2 down")

        assertEquals(listOf(1 to -1, 1 to 1), moves)
    }

    @Test
    fun aNoteAsksForCorrectionAndSentenceCapitals() {
        show(EditUiState(isNew = false, type = CardType.NOTE))

        val asked = inputTypeOf("Text")

        assertEquals(InputType.TYPE_CLASS_TEXT, asked and InputType.TYPE_MASK_CLASS)
        assertEquals(CORRECTED_PROSE, asked and CORRECTED_PROSE)
    }

    @Test
    fun unlockingAsksForADigitPadWithoutExplainingIt() {
        compose.setContent {
            LarovaTheme {
                UnlockScreen(
                    pin = "",
                    onPinChange = {},
                    onUnlock = {},
                    onUseBiometrics = null,
                    wrongPin = false,
                    onBack = {},
                )
            }
        }

        compose.onNodeWithText("Digits only.", useUnmergedTree = true).assertDoesNotExist()
        assertEquals(
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD,
            inputTypeOf("Enter your PIN"),
        )
    }

    @Test
    fun choosingAPinSaysWhatItTakes() {
        compose.setContent {
            LarovaTheme {
                PinSetupScreen(
                    pin = "",
                    repeated = "",
                    onPinChange = {},
                    onRepeatChange = {},
                    onSave = {},
                    error = null,
                    onBack = {},
                )
            }
        }

        assertEquals(
            2,
            compose.onAllNodes(hasText("Digits only."), useUnmergedTree = true).fetchSemanticsNodes().size,
        )
    }

    /** What the keyboard is told, read where the keyboard reads it. */
    private fun inputTypeOf(label: String): Int {
        compose.onNode(hasSetTextAction() and hasText(label)).performScrollTo().performClick()
        compose.waitForIdle()
        val info = EditorInfo()
        compose.runOnUiThread {
            checkNotNull(compose.activity.window.decorView.findFocus()).onCreateInputConnection(info)
        }
        return info.inputType
    }

    private fun press(description: String) {
        compose.onNodeWithContentDescription(description).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun showPeople(editingLanguage: String? = null) = show(
        EditUiState(
            isNew = false,
            type = CardType.PHONE,
            title = "Important numbers",
            contacts = listOf(
                ContactDraft(name = "Mum", number = "0170 1234567"),
                ContactDraft(name = "Dr. Weber", number = "030 998877"),
                ContactDraft(),
            ),
            editingLanguage = editingLanguage,
        ),
        noOpEditCallbacks().copy(
            onRemoveContact = { removed += it },
            onMoveContact = { index, offset -> moves += index to offset },
        ),
    )

    private fun show(state: EditUiState, callbacks: EditCardCallbacks = noOpEditCallbacks()) {
        compose.setContent {
            LarovaTheme { EditCardScreen(state = state, callbacks = callbacks, onBack = {}) }
        }
    }

    private companion object {
        const val CORRECTED_PROSE =
            InputType.TYPE_TEXT_FLAG_AUTO_CORRECT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
    }
}
