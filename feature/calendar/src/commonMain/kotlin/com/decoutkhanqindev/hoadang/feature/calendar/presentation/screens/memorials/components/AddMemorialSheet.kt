package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_plus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsIntent
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_sheet_close
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_sheet_deceased
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_sheet_deceased_note
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_sheet_event
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_sheet_event_note
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_add_sheet_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun AddMemorialSheet(
    isVisible: Boolean,
    onIntent: (MemorialsIntent) -> Unit,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = { onIntent(MemorialsIntent.DismissAddSheet) },
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.memorials_add_sheet_title),
            actionLabel = stringResource(Res.string.memorials_add_sheet_close),
            onAction = { onIntent(MemorialsIntent.DismissAddSheet) },
        )
        AppGlass(
            modifier = Modifier
                .padding(top = 8.dp, bottom = 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape20dp,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                AddRow(
                    title = stringResource(Res.string.memorials_add_sheet_deceased),
                    subtitle = stringResource(Res.string.memorials_add_sheet_deceased_note),
                    colorIcon = DesignRes.drawable.hd_portrait,
                    hasDivider = true,
                    onClick = { onIntent(MemorialsIntent.NavigateToDeceasedForm) },
                )
                AddRow(
                    title = stringResource(Res.string.memorials_add_sheet_event),
                    subtitle = stringResource(Res.string.memorials_add_sheet_event_note),
                    icon = DesignRes.drawable.ic_calendar_plus,
                    hasDivider = false,
                    onClick = { onIntent(MemorialsIntent.NavigateToEventForm()) },
                )
            }
        }
    }
}

@Composable
private fun AddRow(
    title: String,
    subtitle: String,
    colorIcon: DrawableResource? = null,
    icon: DrawableResource? = null,
    hasDivider: Boolean,
    onClick: () -> Unit,
) {
    AppRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        colorIcon = colorIcon,
        hasDivider = hasDivider,
        modifier = Modifier
            .heightIn(min = 68.dp)
            .onClick(action = onClick),
    ) {
        Image(
            painter = painterResource(DesignRes.drawable.ic_caret_right),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            colorFilter = ColorFilter.tint(LocalAppColors.current.textMuted),
        )
    }
}
