package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRadioRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleMediumSemiBold
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaPhrase
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaPhraseState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_custom
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_custom_hint
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_custom_label
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_custom_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_none
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_none_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_subtitle
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun MalaPhraseSheet(
    phrase: MalaPhraseState,
    onIntent: (MalaIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(
        isVisible = phrase.showSheet,
        onDismissRequest = { onIntent(MalaIntent.Phrase.DismissPhraseSheet) },
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.mala_phrase_title),
            subtitle = stringResource(Res.string.mala_phrase_subtitle),
            actionLabel = stringResource(Res.string.mala_done),
            onAction = { onIntent(MalaIntent.Phrase.ConfirmPhrase) },
            isActionEnabled = phrase.canConfirm,
        )
        Column(modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)) {
            phrase.options.forEach { option ->
                AppRadioRow(
                    label = option.text,
                    subtitle = option.note,
                    isSelected = option.id == phrase.draftId,
                    onClick = { onIntent(MalaIntent.Phrase.SelectPhrase(option.id)) },
                    labelStyle = TitleMediumSemiBold,
                    selectedLabelStyle = TitleMedium,
                )
            }
            AppRadioRow(
                label = stringResource(Res.string.mala_phrase_custom),
                subtitle = stringResource(Res.string.mala_phrase_custom_note),
                isSelected = phrase.draftId == MalaPhrase.CUSTOM,
                onClick = { onIntent(MalaIntent.Phrase.SelectPhrase(MalaPhrase.CUSTOM)) },
                hasDivider = phrase.draftId != MalaPhrase.CUSTOM,
            )
            if (phrase.draftId == MalaPhrase.CUSTOM) {
                AppTextField(
                    label = stringResource(Res.string.mala_phrase_custom_label),
                    value = phrase.draftCustom,
                    onValueChange = { onIntent(MalaIntent.Phrase.ChangeCustomPhrase(it)) },
                    hint = stringResource(Res.string.mala_phrase_custom_hint, phrase.draftCustom.length, MalaPhrase.MAX_LENGTH),
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            AppRadioRow(
                label = stringResource(Res.string.mala_phrase_none),
                subtitle = stringResource(Res.string.mala_phrase_none_note),
                isSelected = phrase.draftId == MalaPhrase.NONE,
                onClick = { onIntent(MalaIntent.Phrase.SelectPhrase(MalaPhrase.NONE)) },
                hasDivider = false,
            )
        }
    }
}
