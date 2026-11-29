package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_done
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_convert
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.lunar_sheet_leap_month
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppLunarDateSheet(
    isVisible: Boolean,
    title: String,
    columns: List<AppWheelColumn>,
    onSelect: (columnIndex: Int, itemIndex: Int) -> Unit,
    resultText: String,
    errorText: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isLeapMonth: Boolean? = null,
    leapNote: String = "",
    isLeapEnabled: Boolean = false,
    onLeapMonthChange: (Boolean) -> Unit = {},
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppLunarDateSheetContent(
            title = title,
            columns = columns,
            onSelect = onSelect,
            resultText = resultText,
            errorText = errorText,
            onConfirm = onConfirm,
            isLeapMonth = isLeapMonth,
            leapNote = leapNote,
            isLeapEnabled = isLeapEnabled,
            onLeapMonthChange = onLeapMonthChange,
        )
    }
}

@Composable
private fun AppLunarDateSheetContent(
    title: String,
    columns: List<AppWheelColumn>,
    onSelect: (columnIndex: Int, itemIndex: Int) -> Unit,
    resultText: String,
    errorText: String?,
    onConfirm: () -> Unit,
    isLeapMonth: Boolean?,
    leapNote: String,
    isLeapEnabled: Boolean,
    onLeapMonthChange: (Boolean) -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val hasError = errorText != null

    AppRejectHapticEffect(hasError = hasError)

    AppSheetHeader(
        title = title,
        actionLabel = stringResource(Res.string.action_done),
        onAction = onConfirm,
        isActionEnabled = !hasError,
    )
    AppDateWheel(
        columns = columns,
        onSelect = onSelect,
        modifier = Modifier.padding(top = 10.dp),
    )

    if (isLeapMonth != null) {
        AppRow(
            title = stringResource(Res.string.lunar_sheet_leap_month),
            modifier = Modifier
                .padding(top = 12.dp)
                .toggleable(
                    value = isLeapMonth,
                    interactionSource = null,
                    indication = AppPressIndication,
                    enabled = isLeapEnabled,
                    role = Role.Switch,
                ) { isOn ->
                    haptic(HapticToken.TOGGLE)
                    onLeapMonthChange(isOn)
                },
            subtitle = leapNote,
            titleColor = if (isLeapEnabled) c.textPrimary else c.textMuted,
            hasDivider = false,
        ) {
            AppSwitch(
                isChecked = isLeapMonth,
                modifier = Modifier.dimmed(!isLeapEnabled, alpha = 0.45f),
            )
        }
    }

    Row(
        modifier = Modifier
            .padding(top = 14.dp)
            .fillMaxWidth()
            .appGlass(
                shape = RoundedCornerShape14dp,
                tint = if (hasError) AppGlassTint.RED else AppGlassTint.PRIMARY,
            )
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(if (hasError) Res.drawable.ic_info else Res.drawable.ic_hd_convert),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = if (hasError) c.statusDanger else c.primaryMain,
        )
        Text(
            text = errorText ?: resultText,
            color = if (hasError) c.statusDanger else c.textPrimary,
            style = BodyMediumBold,
        )
    }
}

private fun sampleLunarColumns(isInvalid: Boolean): List<AppWheelColumn> = listOf(
    AppWheelColumn(
        items = (1..30).map { it.toString() },
        selectedIndex = if (isInvalid) 29 else 7,
        label = "Ngày",
        width = 60.dp,
        isInvalid = isInvalid,
    ),
    AppWheelColumn(
        items = listOf("tháng Giêng") + (2..11).map { "tháng $it" } + "tháng Chạp",
        selectedIndex = 10,
        label = "Tháng",
        width = 116.dp,
    ),
    AppWheelColumn(
        items = listOf("Bính Tý 1996", "Đinh Sửu 1997", "Mậu Dần 1998", "Kỷ Mão 1999", "Canh Thìn 2000"),
        selectedIndex = 2,
        label = "Năm",
        width = 140.dp,
    ),
)

@Composable
private fun AppLunarDateSheetSample(isInvalid: Boolean) {
    AppLunarDateSheetContent(
        title = "Ngày mất (âm lịch)",
        columns = sampleLunarColumns(isInvalid),
        onSelect = { _, _ -> },
        resultText = "Dương lịch: Thứ Bảy, 26/12/1998",
        errorText = if (isInvalid) "Tháng 11 năm Mậu Dần chỉ có 29 ngày" else null,
        onConfirm = {},
        isLeapMonth = false,
        leapNote = "Năm Mậu Dần nhuận tháng 5, không nhuận tháng 11",
        isLeapEnabled = false,
        onLeapMonthChange = {},
    )
}

@Preview(widthDp = 360, heightDp = 560)
@Composable
private fun AppLunarDateSheetPreview() {
    AppSheetPreviewBox { AppLunarDateSheetSample(isInvalid = false) }
}

@Preview(widthDp = 360, heightDp = 560)
@Composable
private fun AppLunarDateSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppLunarDateSheetSample(isInvalid = true) }
}

@Preview(widthDp = 360, heightDp = 900, fontScale = 2f)
@Composable
private fun AppLunarDateSheetLargeFontPreview() {
    AppSheetPreviewBox { AppLunarDateSheetSample(isInvalid = false) }
}
