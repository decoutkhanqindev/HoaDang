package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlassPick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_close
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number20
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_toc
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_toc_reading
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_toc_subtitle
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun TocSheet(
    isVisible: Boolean,
    title: String,
    partTitles: List<String>,
    currentPartIndex: Int,
    onSelectPart: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(isVisible = isVisible, onDismissRequest = onDismiss) {
        TocSheetContent(
            title = title,
            partTitles = partTitles,
            currentPartIndex = currentPartIndex,
            onSelectPart = onSelectPart,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun TocSheetContent(
    title: String,
    partTitles: List<String>,
    currentPartIndex: Int,
    onSelectPart: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheetHeader(
        title = stringResource(Res.string.reader_toc),
        subtitle = stringResource(Res.string.reader_toc_subtitle, title, partTitles.size),
        actionLabel = stringResource(DesignRes.string.action_close),
        onAction = onDismiss,
    )
    Column(
        modifier = Modifier
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        partTitles.forEachIndexed { index, partTitle ->
            TocRow(
                number = index + 1,
                title = partTitle,
                isCurrent = index == currentPartIndex,
                onClick = { onSelectPart(index) },
            )
        }
    }
}

@Composable
private fun TocRow(
    number: Int,
    title: String,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val c = LocalAppColors.current
    val tint = if (isCurrent) c.primaryDeep else c.textMuted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(if (isCurrent) Modifier.appGlassPick(RoundedCornerShape14dp, isTinted = true) else Modifier)
            .onClick(shape = RoundedCornerShape14dp, action = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                selected = isCurrent
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = number.toString(),
            modifier = Modifier.widthIn(min = 22.dp),
            color = { tint },
            style = Number20,
        )
        BasicText(
            text = title,
            modifier = Modifier.weight(1f),
            color = { if (isCurrent) c.primaryDeep else c.textPrimary },
            style = if (isCurrent) BodyLargeBold else BodyLargeMedium,
        )
        if (isCurrent) {
            BasicText(
                text = stringResource(Res.string.reader_toc_reading),
                color = { c.primaryDeep },
                style = LabelLarge,
            )
        }
    }
}

@Composable
private fun TocSheetSample() {
    TocSheetContent(
        title = "Bài mẫu",
        partTitles = (1..7).map { "Phần mẫu $it" },
        currentPartIndex = 4,
        onSelectPart = {},
        onDismiss = {},
    )
}

@Preview(widthDp = 360, heightDp = 560)
@Composable
private fun TocSheetPreview() {
    AppSheetPreviewBox { TocSheetSample() }
}

@Preview(widthDp = 360, heightDp = 560)
@Composable
private fun TocSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { TocSheetSample() }
}

@Preview(widthDp = 360, heightDp = 900, fontScale = 2f)
@Composable
private fun TocSheetLargeFontPreview() {
    AppSheetPreviewBox { TocSheetSample() }
}
