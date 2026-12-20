package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_done
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sun
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_background_dark
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_background_ivory
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_background_light
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_background_sample
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_font_sample
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_line_spacing_extra_wide
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_line_spacing_normal
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_line_spacing_wide
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_settings_background
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_settings_font_size
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_settings_font_size_description
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_settings_keep_screen_on
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_settings_line_spacing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_settings_title
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3B2F1E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CB
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ink26281E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ink2A2A1E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFFFDF7
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape10dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim2A2618Alpha12
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim2A2618Alpha20
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleMedium
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppReaderSettingsSheet(
    isVisible: Boolean,
    fontStep: Int,
    background: AppReaderBackground,
    lineSpacing: AppReaderLineSpacing,
    isKeepScreenOn: Boolean,
    onFontStepChange: (Int) -> Unit,
    onBackgroundSelect: (AppReaderBackground) -> Unit,
    onLineSpacingSelect: (AppReaderLineSpacing) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
        scrimColor = Scrim2A2618Alpha20,
    ) {
        AppReaderSettingsSheetContent(
            fontStep = fontStep,
            background = background,
            lineSpacing = lineSpacing,
            isKeepScreenOn = isKeepScreenOn,
            onFontStepChange = onFontStepChange,
            onBackgroundSelect = onBackgroundSelect,
            onLineSpacingSelect = onLineSpacingSelect,
            onKeepScreenOnChange = onKeepScreenOnChange,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AppReaderSettingsSheetContent(
    fontStep: Int,
    background: AppReaderBackground,
    lineSpacing: AppReaderLineSpacing,
    isKeepScreenOn: Boolean,
    onFontStepChange: (Int) -> Unit,
    onBackgroundSelect: (AppReaderBackground) -> Unit,
    onLineSpacingSelect: (AppReaderLineSpacing) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = LocalAppColors.current

    AppSheetHeader(
        title = stringResource(Res.string.reader_settings_title),
        actionLabel = stringResource(Res.string.action_done),
        onAction = onDismiss,
    )

    AppSectionLabel(
        text = stringResource(Res.string.reader_settings_font_size),
        modifier = Modifier.padding(top = 6.dp, bottom = 5.dp),
        startPadding = 0.dp,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.reader_font_sample),
            modifier = Modifier.clearAndSetSemantics {},
            color = c.textMuted,
            style = TitleMedium,
        )
        AppSlider(
            value = fontStep,
            valueRange = 0..4,
            onValueChange = onFontStepChange,
            contentDescription = stringResource(Res.string.reader_settings_font_size_description),
            modifier = Modifier.weight(1f),
            ticks = 5,
        )
        Text(
            text = stringResource(Res.string.reader_font_sample),
            modifier = Modifier.clearAndSetSemantics {},
            color = c.textPrimary,
            style = HeadlineLarge,
        )
    }

    AppSectionLabel(
        text = stringResource(Res.string.reader_settings_background),
        modifier = Modifier.padding(top = 18.dp, bottom = 3.dp),
        startPadding = 0.dp,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AppReaderBackgroundOption(
            label = stringResource(Res.string.reader_background_light),
            fill = PaperFFFDF7,
            ink = Ink2A2A1E,
            isSelected = background == AppReaderBackground.LIGHT,
            onClick = { onBackgroundSelect(AppReaderBackground.LIGHT) },
            modifier = Modifier.weight(1f),
        )
        AppReaderBackgroundOption(
            label = stringResource(Res.string.reader_background_ivory),
            fill = c.readerPaper,
            ink = Brown3B2F1E,
            isSelected = background == AppReaderBackground.IVORY,
            onClick = { onBackgroundSelect(AppReaderBackground.IVORY) },
            modifier = Modifier.weight(1f),
        )
        AppReaderBackgroundOption(
            label = stringResource(Res.string.reader_background_dark),
            fill = Ink26281E,
            ink = CreamECE3CB,
            isSelected = background == AppReaderBackground.DARK,
            onClick = { onBackgroundSelect(AppReaderBackground.DARK) },
            modifier = Modifier.weight(1f),
        )
    }

    AppSectionLabel(
        text = stringResource(Res.string.reader_settings_line_spacing),
        modifier = Modifier.padding(top = 16.dp),
        startPadding = 0.dp,
    )
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppChip(
            text = stringResource(Res.string.reader_line_spacing_normal),
            isSelected = lineSpacing == AppReaderLineSpacing.NORMAL,
            onClick = { onLineSpacingSelect(AppReaderLineSpacing.NORMAL) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        AppChip(
            text = stringResource(Res.string.reader_line_spacing_wide),
            isSelected = lineSpacing == AppReaderLineSpacing.WIDE,
            onClick = { onLineSpacingSelect(AppReaderLineSpacing.WIDE) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        AppChip(
            text = stringResource(Res.string.reader_line_spacing_extra_wide),
            isSelected = lineSpacing == AppReaderLineSpacing.EXTRA_WIDE,
            onClick = { onLineSpacingSelect(AppReaderLineSpacing.EXTRA_WIDE) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }

    AppGlass(
        modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        AppSwitchRow(
            title = stringResource(Res.string.reader_settings_keep_screen_on),
            isChecked = isKeepScreenOn,
            onCheckedChange = onKeepScreenOnChange,
            modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp),
            icon = Res.drawable.ic_sun,
            hasDivider = false,
        )
    }
}

@Composable
private fun AppReaderBackgroundOption(
    label: String,
    fill: Color,
    ink: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current

    Column(
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = null,
                indication = AppPressIndication,
                role = Role.RadioButton,
            ) {
                if (!isSelected) haptic(HapticToken.TOGGLE)
                onClick()
            }
            .then(
                if (isSelected) {
                    Modifier.appGlassPick(RoundedCornerShape16dp, isTinted = true)
                } else {
                    Modifier.appGlass(RoundedCornerShape16dp, blurRadius = 8.dp)
                },
            )
            .padding(top = 12.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 40.dp)
                .background(fill, RoundedCornerShape10dp)
                .border(1.dp, Scrim2A2618Alpha12, RoundedCornerShape10dp)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(Res.string.reader_background_sample), color = ink, style = TitleLarge)
        }
        Text(
            text = label,
            color = if (isSelected) c.primaryDeep else c.textBody,
            style = if (isSelected) BodySmallBold else BodySmallMedium,
        )
    }
}

@Composable
private fun AppReaderSettingsSheetSample() {
    AppReaderSettingsSheetContent(
        fontStep = 2,
        background = AppReaderBackground.LIGHT,
        lineSpacing = AppReaderLineSpacing.WIDE,
        isKeepScreenOn = true,
        onFontStepChange = {},
        onBackgroundSelect = {},
        onLineSpacingSelect = {},
        onKeepScreenOnChange = {},
        onDismiss = {},
    )
}

@Preview(widthDp = 360, heightDp = 560)
@Composable
private fun AppReaderSettingsSheetPreview() {
    AppSheetPreviewBox { AppReaderSettingsSheetSample() }
}

@Preview(widthDp = 360, heightDp = 1000, fontScale = 2f)
@Composable
private fun AppReaderSettingsSheetLargeFontPreview() {
    AppSheetPreviewBox { AppReaderSettingsSheetSample() }
}
