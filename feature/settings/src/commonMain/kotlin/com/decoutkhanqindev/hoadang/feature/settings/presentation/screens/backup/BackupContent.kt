package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_download_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_export
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_image
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.backup.BackupSummaryUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_du_lieu_trong_file_thay_toan_bo
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_file_ngay_co_n_ngay_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_kem_anh_nguoi_da_khuat
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_khoi_phuc
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_khoi_phuc_tu_file
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_khoi_phuc_tu_file_hoi
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_n_ngay_gio_n_su_kien
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_sao_luu_cua_may
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_sao_luu_va_khoi_phuc
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_sao_luu_google
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_sao_luu_icloud
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_chon_file
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_xuat_file
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_xuat_file_sao_luu
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun BackupContent(
    state: BackupState,
    onIntent: (BackupIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 260.dp,
                redY = 300.dp,
                redSize = 150.dp,
                blueX = (-110).dp,
                blueY = 520.dp,
                blueSize = 200.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AppGlass(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(26.dp)
                            .drawIcon(painterResource(DesignRes.drawable.ic_shield_check)) { c.primaryMain },
                    )
                    Column {
                        BasicText(text = stringResource(Res.string.backup_sao_luu_cua_may), color = { c.textPrimary }, style = BodyLargeBold)
                        BasicText(
                            text = stringResource(if (state.isIos) Res.string.backup_sao_luu_icloud else Res.string.backup_sao_luu_google),
                            color = { c.textMuted },
                            style = BodySmall,
                        )
                    }
                }
            }
            BackupCard(
                title = stringResource(Res.string.backup_xuat_file_sao_luu),
                description = stringResource(Res.string.backup_n_ngay_gio_n_su_kien, state.deceasedCount, state.eventCount),
            ) {
                AppSwitchRow(
                    title = stringResource(Res.string.backup_kem_anh_nguoi_da_khuat),
                    isChecked = state.isIncludePhotos,
                    onCheckedChange = { onIntent(BackupIntent.ToggleIncludePhotos(it)) },
                    icon = DesignRes.drawable.ic_image,
                    isEnabled = !state.isBusy,
                    hasDivider = false,
                )
                AppPrimaryButton(
                    text = stringResource(Res.string.backup_xuat_file),
                    onClick = { onIntent(BackupIntent.ExportBackup) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    icon = DesignRes.drawable.ic_export,
                    isEnabled = !state.isBusy,
                    isLoading = state.isExporting,
                    height = 50.dp,
                )
            }
            BackupCard(
                title = stringResource(Res.string.backup_khoi_phuc_tu_file),
                description = stringResource(Res.string.backup_du_lieu_trong_file_thay_toan_bo),
            ) {
                AppSecondaryButton(
                    text = stringResource(Res.string.backup_chon_file),
                    onClick = { onIntent(BackupIntent.PickBackupFile) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    icon = DesignRes.drawable.ic_download_simple,
                    isEnabled = !state.isBusy,
                    isLoading = state.isRestoring,
                    height = 50.dp,
                )
            }
        }
        AppTopBar(
            title = stringResource(Res.string.backup_sao_luu_va_khoi_phuc),
            onNavigateBack = { onIntent(BackupIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        if (state.isBusy) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    },
            )
        }
        val summary = state.restoreSummary
        AppConfirmSheet(
            isVisible = summary != null,
            title = stringResource(Res.string.backup_khoi_phuc_tu_file_hoi),
            description = summary?.let {
                stringResource(Res.string.backup_file_ngay_co_n_ngay_gio, it.exportedDate, it.deceasedCount, it.eventCount)
            }.orEmpty(),
            confirmLabel = stringResource(Res.string.backup_khoi_phuc),
            onConfirm = { onIntent(BackupIntent.ConfirmRestore) },
            onDismiss = { onIntent(BackupIntent.DismissRestore) },
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Composable
private fun BackupCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalAppColors.current
    AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(start = 17.dp, top = 16.dp, end = 17.dp, bottom = 17.dp)) {
            BasicText(text = title, color = { c.textPrimary }, style = TitleLarge)
            BasicText(
                text = description,
                modifier = Modifier.padding(top = 6.dp),
                color = { c.textBody },
                style = BodyMedium,
            )
            content()
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun BackupContentPreview() {
    Theme(isDark = false) { BackupContent(state = BackupState(deceasedCount = 5, eventCount = 2), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun BackupContentRestorePreview() {
    Theme(isDark = false) {
        BackupContent(
            state = BackupState(
                deceasedCount = 5,
                eventCount = 2,
                restoreSummary = BackupSummaryUiModel(exportedDate = "1/12/2026", deceasedCount = 5, eventCount = 2),
            ),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun BackupContentDarkPreview() {
    Theme(isDark = true) { BackupContent(state = BackupState(deceasedCount = 5, eventCount = 2, isExporting = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1300, fontScale = 2f)
@Composable
private fun BackupContentLargeFontPreview() {
    Theme(isDark = false) { BackupContent(state = BackupState(deceasedCount = 5, eventCount = 2), onIntent = {}) }
}
