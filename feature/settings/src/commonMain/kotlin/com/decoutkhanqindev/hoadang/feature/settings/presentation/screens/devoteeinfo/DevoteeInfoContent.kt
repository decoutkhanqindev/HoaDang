package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMarkedText
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPart
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextArea
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_bo
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_bo_thay_doi
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_bo_thay_doi_mo_ta
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_chi_luu_tren_may
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_dia_chi
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_ghi_nhu_khi_khan
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_ho_va_ten_tin_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_luu
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_o_lai
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_o_trong
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_thong_tin_tin_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_xem_truoc_trong_loi_khan
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun DevoteeInfoContent(
    state: DevoteeInfoState,
    onIntent: (DevoteeInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val saveLabel = stringResource(Res.string.devotee_info_luu)
    val empty = stringResource(Res.string.devotee_info_o_trong)

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 360.dp,
                redSize = 160.dp,
                blueX = (-110).dp,
                blueY = 560.dp,
                blueSize = 200.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(start = 16.dp, top = 68.dp, end = 16.dp, bottom = 24.dp),
        ) {
            AppTextField(
                label = stringResource(Res.string.devotee_info_ho_va_ten_tin_chu),
                value = state.fullName,
                onValueChange = { onIntent(DevoteeInfoIntent.ChangeFullName(it)) },
                modifier = Modifier.fillMaxWidth(),
            )
            AppTextArea(
                label = stringResource(Res.string.devotee_info_dia_chi),
                value = state.address,
                onValueChange = { onIntent(DevoteeInfoIntent.ChangeAddress(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                hint = stringResource(Res.string.devotee_info_ghi_nhu_khi_khan),
                minHeight = 52.dp,
            )
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(
                    modifier = Modifier
                        .size(20.dp)
                        .drawIcon(painterResource(DesignRes.drawable.ic_shield_check)) { c.primaryMain },
                )
                BasicText(
                    text = stringResource(Res.string.devotee_info_chi_luu_tren_may),
                    color = { c.textBody },
                    style = BodySmallSemiBold,
                )
            }
            val before = state.previewBeforeName
            if (before != null) {
                val preview = remember(state.fullName, state.address, before, state.previewBetween, state.previewAfterAddress, empty) {
                    previewText(
                        before = before,
                        name = state.fullName.trim().ifEmpty { empty },
                        between = state.previewBetween,
                        address = state.address.trim().ifEmpty { empty },
                        after = state.previewAfterAddress,
                    )
                }
                AppGlass(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    shape = RoundedCornerShape20dp,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BasicText(
                            text = stringResource(Res.string.devotee_info_xem_truoc_trong_loi_khan),
                            color = { c.textMuted },
                            style = LabelMediumSemiBold,
                        )
                        AppMarkedText(
                            text = preview,
                            style = ReadingMedium,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            AppPrimaryButton(
                text = saveLabel,
                onClick = { onIntent(DevoteeInfoIntent.SaveDevoteeInfo) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                isLoading = state.isSaving,
            )
        }
        AppTopBar(
            title = stringResource(Res.string.devotee_info_thong_tin_tin_chu),
            onNavigateBack = { onIntent(DevoteeInfoIntent.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            AppTextButton(
                text = saveLabel,
                onClick = { onIntent(DevoteeInfoIntent.SaveDevoteeInfo) },
                isEnabled = !state.isSaving,
            )
        }
        AppConfirmSheet(
            isVisible = state.showDiscardConfirm,
            title = stringResource(Res.string.devotee_info_bo_thay_doi),
            description = stringResource(Res.string.devotee_info_bo_thay_doi_mo_ta),
            confirmLabel = stringResource(Res.string.devotee_info_bo),
            onConfirm = { onIntent(DevoteeInfoIntent.ConfirmDiscard) },
            onDismiss = { onIntent(DevoteeInfoIntent.DismissDiscard) },
            cancelLabel = stringResource(Res.string.devotee_info_o_lai),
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

private fun previewText(before: String, name: String, between: String, address: String, after: String): AnnotatedString =
    buildAnnotatedString {
        append(before)
        pushStringAnnotation(AppReaderPart.MARK, "")
        append(name)
        pop()
        append(between)
        pushStringAnnotation(AppReaderPart.MARK, "")
        append(address)
        pop()
        append(after)
    }

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun DevoteeInfoContentPreview() {
    Theme(isDark = false) { DevoteeInfoContent(state = previewDevoteeInfoState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun DevoteeInfoContentDarkPreview() {
    Theme(isDark = true) { DevoteeInfoContent(state = previewDevoteeInfoState().copy(fullName = "", address = ""), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1200, fontScale = 2f)
@Composable
private fun DevoteeInfoContentLargeFontPreview() {
    Theme(isDark = false) { DevoteeInfoContent(state = previewDevoteeInfoState(), onIntent = {}) }
}

private fun previewDevoteeInfoState() = DevoteeInfoState(
    fullName = "Nguyễn Văn An",
    address = "phường Hoàn Kiếm, Hà Nội",
    previewBeforeName = "Tín chủ con là ",
    previewBetween = ", ngụ tại ",
    previewAfterAddress = ".",
)
