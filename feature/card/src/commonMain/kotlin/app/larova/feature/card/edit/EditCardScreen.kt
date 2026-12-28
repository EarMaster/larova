package app.larova.feature.card.edit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.larova.core.domain.model.CardType
import app.larova.core.domain.model.MAX_TABLE_COLUMNS
import app.larova.core.ui.component.ColorTokenPicker
import app.larova.core.ui.component.LarovaScaffold
import app.larova.core.ui.icon.BackArrow
import app.larova.core.ui.icon.Lock
import app.larova.core.ui.icon.Symbols
import app.larova.core.ui.icon.Translate
import app.larova.core.ui.icon.Trash
import app.larova.core.ui.icon.symbolImage
import app.larova.core.ui.resources.Res
import app.larova.core.ui.resources.cd_move_down
import app.larova.core.ui.resources.cd_move_up
import app.larova.core.ui.resources.cd_remove_line
import app.larova.core.ui.resources.cd_step_picture
import app.larova.core.ui.resources.edit_add_column
import app.larova.core.ui.resources.edit_add_contact
import app.larova.core.ui.resources.edit_add_item
import app.larova.core.ui.resources.edit_add_picture
import app.larova.core.ui.resources.edit_add_row
import app.larova.core.ui.resources.edit_add_step
import app.larova.core.ui.resources.edit_app_chosen
import app.larova.core.ui.resources.edit_app_label
import app.larova.core.ui.resources.edit_app_none_chosen
import app.larova.core.ui.resources.edit_app_required
import app.larova.core.ui.resources.edit_call_in_help
import app.larova.core.ui.resources.edit_call_name
import app.larova.core.ui.resources.edit_call_number
import app.larova.core.ui.resources.edit_call_relation
import app.larova.core.ui.resources.edit_cancel
import app.larova.core.ui.resources.edit_change_picture
import app.larova.core.ui.resources.edit_choose_app
import app.larova.core.ui.resources.edit_choose_sound
import app.larova.core.ui.resources.edit_choose_type
import app.larova.core.ui.resources.edit_choose_video
import app.larova.core.ui.resources.edit_colour
import app.larova.core.ui.resources.edit_column_number
import app.larova.core.ui.resources.edit_columns
import app.larova.core.ui.resources.edit_contact_number
import app.larova.core.ui.resources.edit_delete
import app.larova.core.ui.resources.edit_delete_folder_question
import app.larova.core.ui.resources.edit_delete_question
import app.larova.core.ui.resources.edit_edit_tile
import app.larova.core.ui.resources.edit_folder_note
import app.larova.core.ui.resources.edit_item_number
import app.larova.core.ui.resources.edit_items
import app.larova.core.ui.resources.edit_language_remove
import app.larova.core.ui.resources.edit_link_caption
import app.larova.core.ui.resources.edit_media_caption
import app.larova.core.ui.resources.edit_media_chosen
import app.larova.core.ui.resources.edit_media_large
import app.larova.core.ui.resources.edit_media_none_chosen
import app.larova.core.ui.resources.edit_media_required
import app.larova.core.ui.resources.edit_new_tile
import app.larova.core.ui.resources.edit_note_text
import app.larova.core.ui.resources.edit_picture_failed
import app.larova.core.ui.resources.edit_record
import app.larova.core.ui.resources.edit_record_failed
import app.larova.core.ui.resources.edit_record_stop
import app.larova.core.ui.resources.edit_recording
import app.larova.core.ui.resources.edit_remove
import app.larova.core.ui.resources.edit_remove_picture
import app.larova.core.ui.resources.edit_reset_daily
import app.larova.core.ui.resources.edit_row_number
import app.larova.core.ui.resources.edit_rows
import app.larova.core.ui.resources.edit_save
import app.larova.core.ui.resources.edit_step_number
import app.larova.core.ui.resources.edit_steps
import app.larova.core.ui.resources.edit_subtitle
import app.larova.core.ui.resources.edit_symbol
import app.larova.core.ui.resources.edit_symbol_change
import app.larova.core.ui.resources.edit_title
import app.larova.core.ui.resources.edit_title_required
import app.larova.core.ui.resources.edit_translation_banner
import app.larova.core.ui.resources.edit_translation_title
import app.larova.core.ui.resources.edit_type_locked
import app.larova.core.ui.resources.edit_web_address
import app.larova.core.ui.resources.edit_web_address_invalid
import app.larova.core.ui.resources.edit_web_label
import app.larova.core.ui.resources.purchase_body
import app.larova.core.ui.resources.purchase_body_support
import app.larova.core.ui.resources.purchase_buy
import app.larova.core.ui.resources.purchase_buy_price
import app.larova.core.ui.resources.purchase_pending
import app.larova.core.ui.resources.purchase_reason
import app.larova.core.ui.resources.purchase_show
import app.larova.core.ui.resources.purchase_title
import app.larova.core.ui.resources.purchase_unavailable
import app.larova.core.ui.resources.tile_app
import app.larova.core.ui.resources.tile_audio
import app.larova.core.ui.resources.tile_call
import app.larova.core.ui.resources.tile_checklist
import app.larova.core.ui.resources.tile_folder
import app.larova.core.ui.resources.tile_guide
import app.larova.core.ui.resources.tile_note
import app.larova.core.ui.resources.tile_table
import app.larova.core.ui.resources.tile_video
import app.larova.core.ui.resources.tile_web
import app.larova.core.ui.theme.Dimens
import app.larova.core.ui.theme.LocalAppMode
import app.larova.core.ui.theme.TileColor
import app.larova.core.ui.theme.resolve
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Making a tile.
 *
 * One scrolling form rather than a wizard. The parents use this rarely but intensively, usually
 * with the child asleep and the phone in one hand, and a five-step wizard for something that fits
 * on one screen turns two minutes of work into ten.
 *
 * The type can only be chosen while creating. Changing it afterwards would mean deciding what to
 * do with content that no longer has a home, and quietly discarding what somebody typed is not a
 * decision this app gets to make.
 */
@Composable
fun EditCardScreen(
    state: EditUiState,
    callbacks: EditCardCallbacks,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmingDelete by remember { mutableStateOf(false) }

    LarovaScaffold(
        // The bar says which language is being written, because everything below it changes with
        // that and a form of Turkish words under a heading reading "Edit tile" is a screen somebody
        // can be halfway through before noticing.
        title = when {
            state.editingLanguage != null ->
                stringResource(Res.string.edit_translation_title, state.editingLanguageName)

            state.isNew -> stringResource(Res.string.edit_new_tile)
            else -> stringResource(Res.string.edit_edit_tile)
        },
        // No help bar. This is parent-view work, opened on purpose, and the red bar is for
        // the moment something is wrong while a child is here.
        onHelp = null,
        // Back out of a translation returns to the tile rather than leaving the editor. The globe
        // is how somebody got here, and Back is what they will reach for to undo that — landing on
        // the start screen instead would lose the place as well as the language.
        onBack = if (state.editingLanguage != null) {
            { callbacks.onEditLanguage(null) }
        } else {
            onBack
        },
        modifier = modifier,
        actions = {
            EditLanguageMenu(state = state, callbacks = callbacks)
        },
    ) { insets ->
        TileForm(
            state = state,
            callbacks = callbacks,
            insets = insets,
            onConfirmDelete = { confirmingDelete = true },
            onCancel = onBack,
        )
    }

    state.picker?.let { picker ->
        LanguagePickerDialog(
            shortlist = picker.shortlist,
            all = picker.all,
            onPick = callbacks.onLanguagePicked,
            onDismiss = callbacks.onDismissLanguagePicker,
        )
    }

    if (confirmingDelete) {
        // Asked rather than offered as an undo: there is no server and no bin, so a deleted tile
        // is gone, and the only honest moment to say so is before it happens.
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text(stringResource(Res.string.edit_delete)) },
            text = {
                Text(
                    // A folder takes its contents with it, and the only honest moment to say how
                    // many is before it happens.
                    if (state.type == CardType.FOLDER && state.folderTileCount > 0) {
                        pluralStringResource(
                            Res.plurals.edit_delete_folder_question,
                            state.folderTileCount,
                            state.folderTileCount,
                        )
                    } else {
                        stringResource(Res.string.edit_delete_question)
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmingDelete = false
                        callbacks.onDelete()
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.edit_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmingDelete = false }) {
                    Text(stringResource(Res.string.edit_cancel))
                }
            },
        )
    }
}

@Composable
private fun TypeFields(state: EditUiState, callbacks: EditCardCallbacks) {
    when (state.type) {
        CardType.GUIDE -> StepList(state = state, callbacks = callbacks)

        CardType.CHECKLIST -> {
            LineList(
                title = stringResource(Res.string.edit_items),
                addLabel = stringResource(Res.string.edit_add_item),
                lines = state.items.map { it.text },
                label = { index -> stringResource(Res.string.edit_item_number, index + 1) },
                onChange = callbacks.onItemChange,
                onAdd = callbacks.onAddItem,
                onRemove = callbacks.onRemoveItem,
                alwaysAsk = state.translating,
            )
            // Whether the ticks clear overnight is the tile's behaviour, not one of its words.
            if (!state.translating) {
                SwitchRow(
                    label = stringResource(Res.string.edit_reset_daily),
                    checked = state.resetDaily,
                    onCheckedChange = callbacks.onResetDailyChange,
                )
            }
        }

        CardType.TABLE -> TableFields(state = state, callbacks = callbacks)

        // Nothing to fill in: what a folder holds is tiles, and they are made inside it afterwards.
        // The line says so, because a form with no fields looks like one that failed to load.
        CardType.FOLDER -> Text(
            text = stringResource(Res.string.edit_folder_note),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        CardType.NOTE -> OutlinedTextField(
            value = state.noteText,
            onValueChange = callbacks.onNoteChange,
            label = { Text(stringResource(Res.string.edit_note_text)) },
            minLines = MIN_NOTE_LINES,
            keyboardOptions = ProseKeyboard,
            modifier = Modifier.fillMaxWidth(),
        )

        CardType.PHONE -> CallFields(state = state, callbacks = callbacks)

        CardType.APP_LINK -> AppLinkFields(state = state, callbacks = callbacks)

        CardType.VIDEO, CardType.AUDIO -> MediaFields(state = state, callbacks = callbacks)

        CardType.WEB -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.webUrl,
                onValueChange = callbacks.onWebUrlChange,
                // An address means the same thing in every language, and a translated one is an
                // address that no longer opens. Shown rather than hidden so a translator can see
                // what the label and the caption are describing.
                enabled = !state.translating,
                label = { Text(stringResource(Res.string.edit_web_address)) },
                isError = state.urlInvalid,
                supportingText = if (state.urlInvalid) {
                    { Text(stringResource(Res.string.edit_web_address_invalid)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.linkCaption,
                onValueChange = callbacks.onLinkCaptionChange,
                label = { Text(stringResource(Res.string.edit_link_caption)) },
                keyboardOptions = ProseKeyboard,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.webLabel,
                onValueChange = callbacks.onWebLabelChange,
                label = { Text(stringResource(Res.string.edit_web_label)) },
                keyboardOptions = ProseKeyboard,
                modifier = Modifier.fillMaxWidth(),
            )
        }

    }
}

/**
 * Choosing a video or a recording, and what to write above it.
 *
 * The size is shown once something is chosen, and said out loud when it is large. Not a limit — a
 * parent who wants a two-minute video of a bedtime song gets one — but a backup is a single file
 * they will be sending through whatever their phone offers, and that is worth knowing before the
 * tile is saved rather than at the moment the transfer fails.
 */
@Composable
private fun MediaFields(state: EditUiState, callbacks: EditCardCallbacks) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (state.mediaId == null) {
                stringResource(Res.string.edit_media_none_chosen)
            } else {
                stringResource(Res.string.edit_media_chosen, state.mediaSizeBytes / BYTES_IN_MB)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // The file is the tile's, in every language it is read in — only the caption is words.
        // The line above still says whether there is one and how big it is.
        if (!state.translating) {
            OutlinedButton(
                onClick = callbacks.onChooseMedia,
                enabled = !state.isRecording,
                modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
            ) {
                Text(
                    stringResource(
                        if (state.type == CardType.VIDEO) {
                            Res.string.edit_choose_video
                        } else {
                            Res.string.edit_choose_sound
                        },
                    ),
                )
            }

            // Recording is offered for sound only. A video tile takes a film the phone's own camera
            // app made, because a camera preview inside Larova would buy a permission for something
            // the phone already does better.
            if (state.type == CardType.AUDIO) {
                RecordingControls(state = state, callbacks = callbacks)
            }
        }

        if (state.mediaIsLarge) {
            Text(
                text = stringResource(Res.string.edit_media_large),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (state.mediaMissing) {
            Text(
                text = stringResource(Res.string.edit_media_required),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        OutlinedTextField(
            value = state.mediaCaption,
            onValueChange = callbacks.onMediaCaptionChange,
            label = { Text(stringResource(Res.string.edit_media_caption)) },
            keyboardOptions = ProseKeyboard,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Record, and then stop.
 *
 * Two states and one button, because that is the whole of it. No level meter and no waveform: a
 * parent recording a bedtime song is looking at the child, not the phone, and the thing they need to
 * be certain of is which of the two states they are in.
 *
 * The word "Recording…" is next to the button rather than only on it, so a screen reader announces
 * that something is happening rather than only what the button would now do.
 */
@Composable
private fun RecordingControls(state: EditUiState, callbacks: EditCardCallbacks) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.isRecording) {
            Text(
                text = stringResource(Res.string.edit_recording),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }

        OutlinedButton(
            onClick = if (state.isRecording) callbacks.onStopRecording else callbacks.onRecord,
            modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
        ) {
            Text(
                stringResource(
                    if (state.isRecording) Res.string.edit_record_stop else Res.string.edit_record,
                ),
            )
        }

        if (state.recordingFailed) {
            Text(
                text = stringResource(Res.string.edit_record_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * Choosing an app, and saying what the tile calls it.
 *
 * Which app is chosen is shown as its own line rather than only inside the button: a parent coming
 * back to this tile in a month needs to see what it points at without opening the picker again.
 */
/**
 * The people a call tile can reach.
 *
 * Rows that repeat, like the steps of a guide and the lines of a checklist, because that is what a
 * tile called "Important numbers" is — and as many of them as the family needs, for the same
 * reason a guide is not capped at eight steps. Each person carries their own "show under Get help"
 * switch: a tile can hold the doctor, the neighbour and the grandmother while only two of them
 * belong behind the red bar.
 */
/** What is on the tile now, and the way to change it. */
@Composable
private fun ChosenSymbol(
    symbolKey: String,
    colorToken: String,
    onChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TileColor.fromKey(colorToken).resolve(LocalAppMode.current)

    Surface(
        onClick = onChange,
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.MinTouchTarget),
        shape = RoundedCornerShape(Dimens.ChipRadius),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(Dimens.MinTouchTarget),
                shape = RoundedCornerShape(Dimens.ChipRadius),
                color = colors.surface,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = symbolImage(symbolKey),
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Text(
                text = Symbols.label(symbolKey),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(Res.string.edit_symbol_change),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CallFields(
    state: EditUiState,
    callbacks: EditCardCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        state.contacts.forEachIndexed { index, contact ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // The heading and the ways to move or remove a row only appear once there is more than
                // one person to tell apart. On a tile with a single number they would be
                // controls asking about a problem nobody has.
                if (state.contacts.size > 1) {
                    val label = stringResource(Res.string.edit_contact_number, index + 1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        LineControls(
                            label = label,
                            canMoveUp = index > 0,
                            canMoveDown = index < state.contacts.lastIndex,
                            canRemove = true,
                            content = listOf(contact.name, contact.number, contact.relation),
                            alwaysAsk = state.translating,
                            onMoveUp = { callbacks.onMoveContact(index, -1) },
                            onMoveDown = { callbacks.onMoveContact(index, 1) },
                            onRemove = { callbacks.onRemoveContact(index) },
                        )
                    }
                }
                OutlinedTextField(
                    value = contact.name,
                    onValueChange = { callbacks.onContactChange(index, contact.copy(name = it)) },
                    label = { Text(stringResource(Res.string.edit_call_name)) },
                    keyboardOptions = NameKeyboard,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = contact.number,
                    onValueChange = { callbacks.onContactChange(index, contact.copy(number = it)) },
                    // A translated phone number is a phone number that no longer rings. Shown
                    // beside the name it belongs to, so somebody writing the names of three people
                    // can tell which of them is which.
                    enabled = !state.translating,
                    label = { Text(stringResource(Res.string.edit_call_number)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = contact.relation,
                    onValueChange = { callbacks.onContactChange(index, contact.copy(relation = it)) },
                    label = { Text(stringResource(Res.string.edit_call_relation)) },
                    keyboardOptions = ProseKeyboard,
                    modifier = Modifier.fillMaxWidth(),
                )
                // Who appears on the help sheet is the tile's, not a language's.
                if (!state.translating) {
                    SwitchRow(
                        label = stringResource(Res.string.edit_call_in_help),
                        checked = contact.inHelpSheet,
                        onCheckedChange = {
                            callbacks.onContactChange(index, contact.copy(inHelpSheet = it))
                        },
                    )
                }
            }
        }

        OutlinedButton(
            onClick = callbacks.onAddContact,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.MinTouchTarget),
        ) {
            Text(stringResource(Res.string.edit_add_contact))
        }
    }
}

@Composable
private fun AppLinkFields(state: EditUiState, callbacks: EditCardCallbacks) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (state.appPackage.isEmpty()) {
                stringResource(Res.string.edit_app_none_chosen)
            } else {
                stringResource(Res.string.edit_app_chosen, state.appPackage)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Which app the tile opens is the tile's. The line above still names it, so the caption
        // and the label being written have something to be about.
        if (!state.translating) {
            OutlinedButton(
                onClick = callbacks.onChooseApp,
                modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
            ) {
                Text(stringResource(Res.string.edit_choose_app))
            }
        }

        if (state.appMissing) {
            Text(
                text = stringResource(Res.string.edit_app_required),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        OutlinedTextField(
            value = state.linkCaption,
            onValueChange = callbacks.onLinkCaptionChange,
            label = { Text(stringResource(Res.string.edit_link_caption)) },
            keyboardOptions = ProseKeyboard,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.appLabel,
            onValueChange = callbacks.onAppLabelChange,
            label = { Text(stringResource(Res.string.edit_app_label)) },
            keyboardOptions = ProseKeyboard,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    if (state.appPickerOpen) {
        AppPickerDialog(
            apps = state.apps,
            query = state.appQuery,
            onQueryChange = callbacks.onAppQueryChange,
            onPick = callbacks.onAppPicked,
            onDismiss = callbacks.onDismissAppPicker,
        )
    }
}

/**
 * Laying out a table on a phone.
 *
 * Headings first, then a block of fields per row, each field labelled with the heading it belongs
 * to. A grid of small cells would be the obvious shape and the wrong one: at 200 % font scale four
 * columns of text fields across a phone leaves nothing legible to type into, and a parent filling
 * this in has the child asleep in the next room.
 *
 * A row is a block rather than a line for the same reason the guide steps are: the label says which
 * heading is being filled in, so nobody has to count columns to find out.
 */
@Composable
private fun TableFields(state: EditUiState, callbacks: EditCardCallbacks) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Section(title = stringResource(Res.string.edit_columns)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.columns.forEachIndexed { index, column ->
                    val label = stringResource(Res.string.edit_column_number, index + 1)
                    // The buttons sit under the field rather than beside it. A heading, three
                    // controls and a text box do not share one line on a phone at the 200 % font
                    // scale this app promises — the box ends up too narrow to read what is in it,
                    // which is the field somebody is actually typing into.
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = column,
                            onValueChange = { callbacks.onColumnChange(index, it) },
                            label = { Text(label) },
                            keyboardOptions = ProseKeyboard,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LineControls(
                            label = label,
                            canMoveUp = index > 0,
                            canMoveDown = index < state.columns.lastIndex,
                            // The last column cannot go: a table with no columns has nowhere to
                            // put a value, and the editor would have nothing left to type into.
                            canRemove = state.columns.size > 1,
                            // The cells as well as the heading, because they go with it.
                            content = listOf(column) +
                                state.rows.map { it.getOrNull(index).orEmpty() },
                            alwaysAsk = state.translating,
                            onMoveUp = { callbacks.onMoveColumn(index, -1) },
                            onMoveDown = { callbacks.onMoveColumn(index, 1) },
                            onRemove = { callbacks.onRemoveColumn(index) },
                        )
                    }
                }
                if (state.columns.size < MAX_TABLE_COLUMNS) {
                    OutlinedButton(
                        onClick = callbacks.onAddColumn,
                        modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
                    ) {
                        Text(stringResource(Res.string.edit_add_column))
                    }
                }
            }
        }

        Section(title = stringResource(Res.string.edit_rows)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.rows.forEachIndexed { rowIndex, row ->
                    val rowLabel = stringResource(Res.string.edit_row_number, rowIndex + 1)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = rowLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            LineControls(
                                label = rowLabel,
                                canMoveUp = rowIndex > 0,
                                canMoveDown = rowIndex < state.rows.lastIndex,
                                canRemove = true,
                                content = row,
                                alwaysAsk = state.translating,
                                onMoveUp = { callbacks.onMoveRow(rowIndex, -1) },
                                onMoveDown = { callbacks.onMoveRow(rowIndex, 1) },
                                onRemove = { callbacks.onRemoveRow(rowIndex) },
                            )
                        }
                        state.columns.forEachIndexed { columnIndex, column ->
                            val heading = column.ifBlank {
                                stringResource(Res.string.edit_column_number, columnIndex + 1)
                            }
                            OutlinedTextField(
                                value = row.getOrNull(columnIndex).orEmpty(),
                                onValueChange = { callbacks.onCellChange(rowIndex, columnIndex, it) },
                                label = { Text(heading) },
                                keyboardOptions = ProseKeyboard,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = callbacks.onAddRow,
                    modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
                ) {
                    Text(stringResource(Res.string.edit_add_row))
                }
            }
        }
    }
}

/**
 * A guide step: the line of text, and the picture that goes with it.
 *
 * Steps have the picture and checklist items do not, which is why this is not [LineList] with a
 * flag. A picture belongs to a step of a guide — showing which cupboard, which button, which of
 * the two blue boxes — and a list of things to tick off has nowhere to put one.
 */
@Composable
private fun StepList(state: EditUiState, callbacks: EditCardCallbacks) {
    Section(title = stringResource(Res.string.edit_steps)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.steps.forEachIndexed { index, step ->
                val label = stringResource(Res.string.edit_step_number, index + 1)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        OutlinedTextField(
                            value = step.text,
                            onValueChange = { callbacks.onStepChange(index, it) },
                            label = { Text(label) },
                            keyboardOptions = ProseKeyboard,
                            modifier = Modifier.weight(1f),
                        )
                        RemoveButton(
                            label = label,
                            content = listOf(step.text),
                            // A picture is content too, and it has no words to show for itself.
                            alwaysAsk = state.translating || step.mediaId != null,
                            onRemove = { callbacks.onRemoveStep(index) },
                        )
                    }
                    // The picture stays on screen while a language is being written, without the
                    // buttons that change it: a step's picture is the same picture in every
                    // language, and it is often the thing that says what the step is about.
                    StepPicture(
                        stepNumber = index + 1,
                        picture = step.mediaId?.let { state.pictures[it] },
                        hasPicture = step.mediaId != null,
                        onPick = { callbacks.onPickPicture(index) },
                        onRemove = { callbacks.onRemovePicture(index) },
                        structural = !state.translating,
                    )
                }
            }

            if (state.pictureFailed) {
                // Said rather than swallowed: the person watched the gallery close and has no other
                // way to tell that nothing arrived.
                Text(
                    text = stringResource(Res.string.edit_picture_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            OutlinedButton(
                onClick = callbacks.onAddStep,
                modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
            ) {
                Text(stringResource(Res.string.edit_add_step))
            }
        }
    }
}

/**
 * The picture on one step, with the two things that can be done to it.
 *
 * Wrapping rather than one fixed row: at 200 % font scale a thumbnail and two buttons do not fit
 * across a phone, and the alternative to wrapping is a label cut in half.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepPicture(
    stepNumber: Int,
    picture: ImageBitmap?,
    hasPicture: Boolean,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    /** False while another language is being written: the picture is the tile's, in all of them. */
    structural: Boolean = true,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (picture != null) {
            Image(
                bitmap = picture,
                contentDescription = stringResource(Res.string.cd_step_picture, stepNumber),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .size(72.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
            )
        }
        if (structural) {
            TextButton(
                onClick = onPick,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .heightIn(min = Dimens.MinTouchTarget),
            ) {
                Text(
                    stringResource(
                        if (hasPicture) {
                            Res.string.edit_change_picture
                        } else {
                            Res.string.edit_add_picture
                        },
                    ),
                )
            }
            if (hasPicture) {
                TextButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .heightIn(min = Dimens.MinTouchTarget),
                ) {
                    Text(stringResource(Res.string.edit_remove_picture))
                }
            }
        }
    }
}

/**
 * Checklist items: a numbered line, a way to remove it, and a way to add another.
 */
@Composable
private fun LineList(
    title: String,
    addLabel: String,
    lines: List<String>,
    label: @Composable (Int) -> String,
    onChange: (Int, String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    /** See [RemoveButton]. */
    alwaysAsk: Boolean,
    /**
     * Whether the list's own shape can change here.
     *
     * False while one of the tile's other languages is open: a translation has the same lines as
     * the tile, in the same order, and adding or removing one would be a list with more things on
     * it in one language than another. The words stay editable, which is the whole point.
     */
    structural: Boolean = true,
) {
    Section(title = title) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lines.forEachIndexed { index, line ->
                val lineLabel = label(index)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OutlinedTextField(
                        value = line,
                        onValueChange = { onChange(index, it) },
                        label = { Text(lineLabel) },
                        keyboardOptions = ProseKeyboard,
                        modifier = Modifier.weight(1f),
                    )
                    if (structural) {
                        RemoveButton(
                            label = lineLabel,
                            content = listOf(line),
                            alwaysAsk = alwaysAsk,
                            onRemove = { onRemove(index) },
                        )
                    }
                }
            }
            if (structural) {
                OutlinedButton(
                    onClick = onAdd,
                    modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
                ) {
                    Text(addLabel)
                }
            }
        }
    }
}

/**
 * The offer itself, once the lock button above the form has been tapped.
 *
 * Not the resting state, and that is the whole design. The card covered the form it was
 * advertising — six lines of sales copy in front of the very fields they were selling — so the
 * price arrived before there was anything to weigh it against. Now the form is what you see
 * first, dimmed, and this arrives when somebody asks for it.
 *
 * Taps are swallowed, scrolling is not. A long form — a table, a guide with several steps — has to
 * remain readable end to end, and that is doubly true at the 200 % font scale this app promises, so
 * `detectTapGestures` consumes the presses that would focus a field while vertical drags still
 * reach the scrolling column above.
 *
 * There is no fold-away button and no dismiss. For a new tile the type picker is still live above
 * the cover, so choosing something else is the way out; for a saved tile the way out is Back,
 * because the type of a tile that already exists never changes anyway.
 */
@Composable
private fun BoxScope.UnlockOverlay(
    type: CardType,
    price: String?,
    message: OfferMessage?,
    onBuy: (() -> Unit)?,
) {
    // Two siblings rather than a card nested in the scrim. `matchParentSize` contributes no size,
    // so the scrim takes the form's height; the card is aligned instead, which does contribute, so
    // a card taller than the form it covers grows the Box rather than being clipped. That is the
    // case at a 200 % font scale over a one-field type like Note.
    Box(
        modifier = Modifier
            .matchParentSize()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = SCRIM_ALPHA))
            .pointerInput(Unit) { detectTapGestures { } },
    )
    Surface(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(vertical = 24.dp),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(imageVector = Lock, contentDescription = null)
            Text(
                text = stringResource(Res.string.purchase_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.purchase_reason, stringResource(type.label)),
                style = MaterialTheme.typography.bodyLarge,
            )
            // Two paragraphs, because they answer different questions: what the payment is, then
            // who it goes to. One block ran them together and read like a page of terms.
            Text(
                text = stringResource(Res.string.purchase_body),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(Res.string.purchase_body_support),
                style = MaterialTheme.typography.bodyMedium,
            )
            message?.let {
                Text(
                    text = when (it) {
                        OfferMessage.PENDING -> stringResource(Res.string.purchase_pending)
                        OfferMessage.UNAVAILABLE ->
                            stringResource(Res.string.purchase_unavailable)
                    },
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Button(
                onClick = { onBuy?.invoke() },
                // Null in a build with nothing for sale. Nothing is locked there, so this
                // should be unreachable — disabled rather than absent, because a button that
                // silently does nothing is worse than one that says it cannot.
                enabled = onBuy != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.MinTouchTarget),
            ) {
                Text(
                    // Play's own price when the store answered, the plain label when it did
                    // not. Never a number written here: only Play prices for a country.
                    text = price
                        ?.let { stringResource(Res.string.purchase_buy_price, it) }
                        ?: stringResource(Res.string.purchase_buy),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TypePicker(
    types: List<CardType>,
    selected: CardType,
    locked: Set<CardType>,
    onSelect: (CardType) -> Unit,
) {
    // Read once rather than per chip: stringResource inside the loop is the same lookup ten times.
    val lockedDescription = stringResource(Res.string.edit_type_locked)
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (type in types) {
            val isLocked = type in locked
            FilterChip(
                selected = type == selected,
                // A locked chip selects like any other and its fields are built as usual; the
                // screen then covers them with the offer. Somebody can therefore look at what
                // buying would get them before deciding, which a dialog in front of a form they
                // never saw does not allow. The padlock is what says it is not paid for yet.
                onClick = { onSelect(type) },
                label = { Text(stringResource(type.label)) },
                leadingIcon = if (isLocked) {
                    {
                        Icon(
                            imageVector = Lock,
                            // Null: the state is announced by the chip's own description below,
                            // so a screen reader should not read "lock" twice per chip.
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .semantics {
                        if (isLocked) stateDescription = lockedDescription
                    },
            )
        }
    }
}

/**
 * The whole tile: its words, its type, its colour and its symbol.
 *
 * Split from the frame around it when the editor learned to switch language in place. The frame
 * is shared — same bar, same globe, same Back — and what changes underneath it is this or the
 * words-only form beside it, which is a choice better made in one line than inside a function
 * that already runs to a screenful per tile type.
 */
@Composable
private fun TileForm(
    state: EditUiState,
    callbacks: EditCardCallbacks,
    insets: PaddingValues,
    onConfirmDelete: () -> Unit,
    onCancel: () -> Unit,
) {
        // Whether the offer is covering the form: a function of the chosen type, not of a tap.
        // A purchase that completes elsewhere empties `lockedTypes` and the cover simply lifts.
        val offerCovers = state.type in state.lockedTypes

        // Folded by default, and folded again for the next type: `remember(state.type)`, so
        // reading the offer for Video and then choosing Audio does not land on an open card
        // somebody has to fold away before they can see the second form.
        var offerOpen by remember(state.type) { mutableStateOf(false) }
        val lockedFormDescription = stringResource(Res.string.edit_type_locked)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Says which language is being written, and that the greyed fields are the tile's own.
            // Without it, a call tile whose numbers will not take a keystroke reads as broken
            // rather than as deliberate — the fields are shown precisely so a translator can see
            // what they belong to, and something has to say why they do not accept typing.
            if (state.translating) {
                Text(
                    text = stringResource(
                        Res.string.edit_translation_banner,
                        state.editingLanguageName,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (state.isNew) {
                Section(title = stringResource(Res.string.edit_choose_type)) {
                    TypePicker(
                        types = editableTypes(state.isNested),
                        selected = state.type,
                        locked = state.lockedTypes,
                        onSelect = callbacks.onTypeChange,
                    )
                }
            }

            // Folded, the offer is this button and nothing else.
            //
            // In the flow rather than laid over the Box, because centring it there put it on top
            // of the Title field and read as a broken layout. Here it sits where a heading would,
            // directly under the chip that was just tapped, and the form below it stays whole.
            if (offerCovers && !offerOpen) {
                Button(
                    onClick = { offerOpen = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.MinTouchTarget),
                ) {
                    // No description on the icon: the label says it, and a screen reader should
                    // not read "lock" twice — the same reason the locked chips leave theirs null.
                    Icon(imageVector = Lock, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(Res.string.purchase_show))
                }
            }

            // The form, and — once the button above is tapped — the offer that covers it.
            //
            // The type picker stays outside and stays live, so somebody looking at a locked type
            // can simply choose a different one. For an existing tile there is no picker, and the
            // way out is Back — which is correct, since the type of a saved tile never changes.
            Box {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    // Dimmed rather than scrimmed. A wash of `surface` over a `background` page is
                    // all but invisible in light mode, so the form looked live while swallowing
                    // every tap; fading the content itself is how every disabled control on the
                    // platform reads, and it keeps the labels legible — which is the entire point
                    // of folding the offer away.
                    modifier = if (offerCovers) {
                        Modifier.alpha(COVERED_FORM_ALPHA)
                    } else {
                        Modifier
                    },
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = callbacks.onTitleChange,
                        label = { Text(stringResource(Res.string.edit_title)) },
                        isError = state.titleMissing,
                        supportingText = if (state.titleMissing) {
                            { Text(stringResource(Res.string.edit_title_required)) }
                        } else {
                            null
                        },
                        keyboardOptions = ProseKeyboard,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = state.subtitle,
                        onValueChange = callbacks.onSubtitleChange,
                        label = { Text(stringResource(Res.string.edit_subtitle)) },
                        keyboardOptions = ProseKeyboard,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    TypeFields(state = state, callbacks = callbacks)

                    // Colour and symbol are the tile's, in every language it is read in. Left out
                    // rather than greyed: unlike a phone number, neither is a word, so there is
                    // nothing here for somebody translating to refer to.
                    if (!state.translating) {
                    Section(title = stringResource(Res.string.edit_colour)) {
                        ColorTokenPicker(
                            selectedToken = state.colorToken,
                            onSelect = callbacks.onColorChange,
                        )
                    }

                    Section(title = stringResource(Res.string.edit_symbol)) {
                        // The chosen symbol and its name, and a way to the screen that holds the rest.
                        // Three hundred drawings inline pushed the title, the colour and Save off a phone.
                        ChosenSymbol(
                            symbolKey = state.symbolKey,
                            colorToken = state.colorToken,
                            onChange = callbacks.onChooseSymbol,
                        )
                    }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = Dimens.MinTouchTarget),
                        ) {
                            Text(stringResource(Res.string.edit_cancel))
                        }
                        Button(
                            onClick = callbacks.onSave,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = Dimens.MinTouchTarget),
                        ) {
                            Text(stringResource(Res.string.edit_save))
                        }
                    }

                    // Deleting the tile is not offered while one of its languages is open: the
                    // destructive thing in reach there is removing that language, and the two are
                    // one tap apart on a screen where the difference is a whole tile.
                    if (state.translating) {
                        if (state.translationExists) {
                            TextButton(
                                onClick = callbacks.onRemoveLanguage,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = Dimens.MinTouchTarget)
                                    .padding(bottom = 16.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.edit_language_remove),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    } else if (!state.isNew) {
                        TextButton(
                            onClick = onConfirmDelete,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = Dimens.MinTouchTarget)
                                .padding(bottom = 16.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.edit_delete),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }

                if (offerCovers && offerOpen) {
                    UnlockOverlay(
                        type = state.type,
                        price = state.offerPrice,
                        message = state.offerMessage,
                        onBuy = callbacks.onBuyUnlock,
                    )
                } else if (offerCovers) {
                    // Invisible, and only there to eat the taps that would focus a field nobody
                    // can fill. Scrolling still reaches the column, which a long form needs.
                    //
                    // TalkBack gets the same deal the eye does: the fields stay readable, because
                    // judging whether a Video tile is worth paying for means knowing what it asks
                    // for, and this node is what says they are not yours yet.
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .pointerInput(Unit) { detectTapGestures { } }
                            .semantics {
                                disabled()
                                contentDescription = lockedFormDescription
                            },
                    )
                }
            }
        }
}

/**
 * Move one line of a table, or one person on a call tile, up or down, or take it out.
 *
 * The same three controls for a column as for a row, because they are the same question asked of
 * the two directions a table has. Up and down rather than start and end even for columns: in the
 * editor a table's columns are a vertical list of headings, so the buttons describe what they do
 * *here* — and moving a heading up is what makes it the first column on the tile, whichever side
 * that is read from.
 *
 * Disabled at the ends rather than absent. A row of buttons that changes length as a line reaches
 * the top is a row whose buttons move under the finger about to press them.
 */
@Composable
private fun LineControls(
    label: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canRemove: Boolean,
    content: List<String>,
    alwaysAsk: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(
            onClick = onMoveUp,
            enabled = canMoveUp,
            modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
        ) {
            Icon(
                // The back arrow rotated a quarter turn, as the arrange screen does it: one
                // drawing, and it mirrors correctly in right-to-left layouts because the original
                // does.
                imageVector = BackArrow,
                contentDescription = stringResource(Res.string.cd_move_up, label),
                modifier = Modifier.graphicsLayer { rotationZ = QUARTER_TURN },
            )
        }
        IconButton(
            onClick = onMoveDown,
            enabled = canMoveDown,
            modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
        ) {
            Icon(
                imageVector = BackArrow,
                contentDescription = stringResource(Res.string.cd_move_down, label),
                modifier = Modifier.graphicsLayer { rotationZ = -QUARTER_TURN },
            )
        }
        if (canRemove) {
            // A gap, because the three are not three of a kind. Two arrows that move a line and one
            // that removes it read as three directions when they sit flush together — and the one
            // that is not a direction is the one that cannot be undone.
            Spacer(modifier = Modifier.width(16.dp))
            RemoveButton(
                label = label,
                content = content,
                alwaysAsk = alwaysAsk,
                onRemove = onRemove,
            )
        }
    }
}

/**
 * Takes one line out of a list, and asks first when there is something on it to lose.
 *
 * The question shows what is about to go rather than describing it. "Remove Person 2?" is a
 * question about a position; a name and a number is something a parent can recognise as the wrong
 * one. An empty line goes at once, because asking about nothing teaches people to press through
 * the question that matters.
 *
 * [alwaysAsk] is for when the form cannot see everything that would be lost: a picture on a step,
 * or a tile open in another language, where a line still empty here may be full in the others.
 */
@Composable
private fun RemoveButton(
    label: String,
    content: List<String>,
    alwaysAsk: Boolean,
    onRemove: () -> Unit,
) {
    var asking by remember { mutableStateOf(false) }
    val written = content.filter { it.isNotBlank() }
    val description = stringResource(Res.string.cd_remove_line, label)

    IconButton(
        onClick = { if (alwaysAsk || written.isNotEmpty()) asking = true else onRemove() },
        modifier = Modifier.heightIn(min = Dimens.MinTouchTarget),
    ) {
        Icon(imageVector = Trash, contentDescription = description)
    }

    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(description) },
            text = if (written.isEmpty()) {
                null
            } else {
                {
                    Text(
                        text = written.joinToString("\n"),
                        maxLines = MAX_REMOVED_LINES,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        asking = false
                        onRemove()
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.edit_remove),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) {
                    Text(stringResource(Res.string.edit_cancel))
                }
            },
        )
    }
}

/** Enough to recognise what is going, without a long step pushing the buttons off the dialog. */
private const val MAX_REMOVED_LINES = 6

/**
 * What the editor asks of the keyboard for anything written in sentences.
 *
 * Both are requests a keyboard is free to ignore. Correction is what Compose asks for anyway and is
 * named so that it stays asked for; the capital at the start of a sentence is not, and without it
 * every step of a guide began in lower case unless somebody reached for shift.
 */
private val ProseKeyboard = KeyboardOptions(
    capitalization = KeyboardCapitalization.Sentences,
    autoCorrectEnabled = true,
)

/** A person's name: a capital on every word. */
private val NameKeyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words)

private const val QUARTER_TURN = 90f

/** One switch and its label, with the whole row as the target. */
@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.MinTouchTarget)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        // null: the row above carries the semantics, so a screen reader announces one switch.
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

/** The names the tile types already have in the interface — no second vocabulary for the editor. */
private val CardType.label: StringResource
    get() = when (this) {
        CardType.GUIDE -> Res.string.tile_guide
        CardType.CHECKLIST -> Res.string.tile_checklist
        CardType.NOTE -> Res.string.tile_note
        CardType.TABLE -> Res.string.tile_table
        CardType.FOLDER -> Res.string.tile_folder
        CardType.APP_LINK -> Res.string.tile_app
        CardType.VIDEO -> Res.string.tile_video
        CardType.AUDIO -> Res.string.tile_audio
        CardType.PHONE -> Res.string.tile_call
        CardType.WEB -> Res.string.tile_web
    }

/**
 * Enough to say "not yours yet" and still let the form read through it clearly. The first attempt
 * at 0.93 hid the fields almost completely, which turned the cover back into a dialog with extra
 * steps — the very thing it replaces. The point is to see what you would be buying.
 */
private const val SCRIM_ALPHA = 0.72f

/**
 * How far the form fades while it is not paid for.
 *
 * High enough that every field, label and colour swatch stays legible — that is the whole reason
 * the offer folds away — and low enough that it does not look like it is waiting for typing that
 * will not be accepted.
 */
private const val COVERED_FORM_ALPHA = 0.6f

private const val MIN_NOTE_LINES = 6

/** The size is shown in whole megabytes; a file this matters for is never a few kilobytes. */
private const val BYTES_IN_MB = 1024 * 1024

/**
 * The editor's callbacks in one place.
 *
 * A screen with two dozen lambdas in its signature is unreadable at the call site and impossible
 * to add to without touching every caller. Bundling them keeps the screen stateless, which is what
 * lets it be previewed and screenshot-tested without a ViewModel.
 */
data class EditCardCallbacks(
    val onTypeChange: (CardType) -> Unit,
    /**
     * Opens the store's own purchase sheet. Null in a build with nothing for sale, the same way
     * `onUseBiometrics` is null on a phone with no sensor: the screen is told what is possible
     * rather than asking a service that `:feature:card` should not know about.
     */
    val onBuyUnlock: (() -> Unit)?,
    val onTitleChange: (String) -> Unit,
    val onSubtitleChange: (String) -> Unit,
    val onColorChange: (String) -> Unit,
    val onSymbolChange: (String) -> Unit,
    val onChooseSymbol: () -> Unit,
    val onStepChange: (Int, String) -> Unit,
    val onAddStep: () -> Unit,
    val onRemoveStep: (Int) -> Unit,
    /** Opens the photo picker for one step. Both halves of it live outside the ViewModel. */
    val onPickPicture: (Int) -> Unit,
    val onRemovePicture: (Int) -> Unit,
    val onItemChange: (Int, String) -> Unit,
    val onAddItem: () -> Unit,
    val onRemoveItem: (Int) -> Unit,
    val onColumnChange: (Int, String) -> Unit,
    val onAddColumn: () -> Unit,
    val onRemoveColumn: (Int) -> Unit,
    val onCellChange: (Int, Int, String) -> Unit,
    val onMoveColumn: (Int, Int) -> Unit,
    val onAddRow: () -> Unit,
    val onRemoveRow: (Int) -> Unit,
    /** Second argument is -1 or 1: one place, which is all a table needs to be rearranged. */
    val onMoveRow: (Int, Int) -> Unit,
    val onResetDailyChange: (Boolean) -> Unit,
    val onNoteChange: (String) -> Unit,
    val onContactChange: (Int, ContactDraft) -> Unit,
    val onAddContact: () -> Unit,
    val onRemoveContact: (Int) -> Unit,
    /** Second argument is -1 or 1, as it is for a table row. */
    val onMoveContact: (Int, Int) -> Unit,
    val onWebUrlChange: (String) -> Unit,
    val onWebLabelChange: (String) -> Unit,
    val onLinkCaptionChange: (String) -> Unit,
    val onChooseApp: () -> Unit,
    val onAppQueryChange: (String) -> Unit,
    val onAppPicked: (AppChoice) -> Unit,
    val onDismissAppPicker: () -> Unit,
    val onAppLabelChange: (String) -> Unit,
    val onChooseMedia: () -> Unit,
    val onMediaCaptionChange: (String) -> Unit,
    /** Asks for the microphone if it has not been granted, and starts once it has. */
    val onRecord: () -> Unit,
    val onStopRecording: () -> Unit,
    val onSave: () -> Unit,
    val onDelete: () -> Unit,
    /**
     * Switches which language the editor is writing. Null is the tile itself.
     *
     * The editor changes in place rather than opening a second screen, so this is a state change
     * and not a navigation — which is why it can save what is on screen first without a back stack
     * entry appearing between the two languages.
     */
    val onEditLanguage: (String?) -> Unit,
    /** Opens the picker: `true` for the language the tile is written in, `false` to add one. */
    val onPickLanguage: (Boolean) -> Unit,
    val onLanguagePicked: (String) -> Unit,
    val onDismissLanguagePicker: () -> Unit,
    /** Removes the language being edited. Only ever offered on one that is already stored. */
    val onRemoveLanguage: () -> Unit,
    /**
     * Hands the words on screen to a translation app. Null when nothing on this phone will take
     * them — the same shape as `onBuyUnlock`, and for the same reason: the screen is told what is
     * possible rather than asking a platform this module should not know about.
     */
    val onTranslate: ((String) -> Unit)?,
)

/**
 * Built from a ViewModel in one place, so a screen cannot be wired to the wrong handler.
 *
 * [openPicturePicker] comes from outside: the photo picker is the platform's, and this module is
 * the same code on a phone that has no such thing. The ViewModel is told which step first, so that
 * whatever comes back has somewhere to land.
 */
fun EditCardViewModel.callbacks(
    openSymbolPicker: () -> Unit = {},
    openPicturePicker: () -> Unit = {},
    openVideoPicker: () -> Unit = {},
    openSoundPicker: () -> Unit = {},
    requestMicrophone: () -> Unit = {},
    // Null by default so the previews and the screenshot fixtures need not know about the store,
    // nor about what else is installed on the phone.
    translate: ((String) -> Unit)? = null,
    buyUnlock: (() -> Unit)? = null,
) = EditCardCallbacks(
    onTypeChange = ::onTypeChange,
    onBuyUnlock = buyUnlock,
    onTitleChange = ::onTitleChange,
    onSubtitleChange = ::onSubtitleChange,
    onColorChange = ::onColorChange,
    onSymbolChange = ::onSymbolChange,
    onChooseSymbol = openSymbolPicker,
    onStepChange = ::onStepChange,
    onAddStep = ::onAddStep,
    onRemoveStep = ::onRemoveStep,
    onPickPicture = { index ->
        onPickPictureFor(index)
        openPicturePicker()
    },
    onRemovePicture = ::onRemovePicture,
    onItemChange = ::onItemChange,
    onAddItem = ::onAddItem,
    onRemoveItem = ::onRemoveItem,
    onColumnChange = ::onColumnChange,
    onAddColumn = ::onAddColumn,
    onRemoveColumn = ::onRemoveColumn,
    onCellChange = ::onCellChange,
    onMoveColumn = ::onMoveColumn,
    onAddRow = ::onAddRow,
    onRemoveRow = ::onRemoveRow,
    onMoveRow = ::onMoveRow,
    onResetDailyChange = ::onResetDailyChange,
    onNoteChange = ::onNoteChange,
    onContactChange = ::onContactChange,
    onAddContact = ::onAddContact,
    onRemoveContact = ::onRemoveContact,
    onMoveContact = ::onMoveContact,
    onWebUrlChange = ::onWebUrlChange,
    onWebLabelChange = ::onWebLabelChange,
    onLinkCaptionChange = ::onLinkCaptionChange,
    onChooseApp = ::onChooseApp,
    onAppQueryChange = ::onAppQueryChange,
    onAppPicked = ::onAppPicked,
    onDismissAppPicker = ::onDismissAppPicker,
    onAppLabelChange = ::onAppLabelChange,
    // Which picker opens is a question about the tile being made, and the ViewModel is the one
    // holding that. The screen would have to be told the same thing twice to decide it itself.
    onChooseMedia = {
        if (state.value.type == CardType.VIDEO) openVideoPicker() else openSoundPicker()
    },
    onMediaCaptionChange = ::onMediaCaptionChange,
    // The permission question is the platform's; starting the recorder once it is answered is this
    // ViewModel's. The screen wires the first to the second.
    onRecord = requestMicrophone,
    onStopRecording = ::onStopRecording,
    onSave = ::onSave,
    onDelete = ::onDelete,
    onEditLanguage = ::onEditLanguage,
    onPickLanguage = ::onPickLanguage,
    onLanguagePicked = ::onLanguagePicked,
    onDismissLanguagePicker = ::onDismissPicker,
    onRemoveLanguage = ::onRemoveLanguage,
    onTranslate = translate,
)
