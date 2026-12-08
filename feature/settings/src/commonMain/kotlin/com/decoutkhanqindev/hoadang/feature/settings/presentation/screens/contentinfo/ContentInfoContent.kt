package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_counter_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sparkle
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_am_lich
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_ban_dich_ghi_o_trang_tung_bai
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_ban_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_bo_luat_lao_dong
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_ca_dao_tuc_ngu
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_cap_nhat_ngay
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_cau_moi_ngay
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_dip_le_ngay_nghi_le
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_kiem_tra_cap_nhat
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_kinh_va_chu
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_nguon_ghi_o_trang_tung_bai
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_nguon_theo_loai_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_thay_chu_sai
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_thuat_toan_ho_ngoc_duc
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_van_khan
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun ContentInfoContent(
    state: ContentInfoState,
    onIntent: (ContentInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 270.dp,
                redY = 110.dp,
                redSize = 140.dp,
                blueX = (-120).dp,
                blueY = 330.dp,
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
        ) {
            AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
                Column(modifier = Modifier.padding(start = 17.dp, top = 16.dp, end = 17.dp, bottom = 17.dp)) {
                    BasicText(text = stringResource(Res.string.content_info_ban_noi_dung), color = { c.textMuted }, style = LabelMediumSemiBold)
                    BasicText(text = state.contentVersion, color = { c.textPrimary }, style = DisplayMedium)
                    if (state.updatedDate.isNotEmpty()) {
                        BasicText(
                            text = stringResource(Res.string.content_info_cap_nhat_ngay, state.updatedDate),
                            color = { c.textMuted },
                            style = BodySmall,
                        )
                    }
                    AppSecondaryButton(
                        text = stringResource(Res.string.content_info_kiem_tra_cap_nhat),
                        onClick = { onIntent(ContentInfoIntent.CheckContentUpdate) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                        isEnabled = !state.isChecking,
                        isLoading = state.isChecking,
                        height = 48.dp,
                    )
                }
                AppSeal(
                    size = 56.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 26.dp, end = 17.dp),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(24.dp)
                            .drawIcon(painterResource(DesignRes.drawable.ic_check)) { c.accentRed },
                    )
                }
            }
            AppSectionLabel(
                text = stringResource(Res.string.content_info_nguon_theo_loai_noi_dung),
                modifier = Modifier.padding(top = 22.dp),
            )
            AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
                Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 2.dp)) {
                    AppRow(
                        title = stringResource(Res.string.content_info_van_khan),
                        subtitle = stringResource(Res.string.content_info_nguon_ghi_o_trang_tung_bai),
                        icon = DesignRes.drawable.ic_hd_scroll,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_kinh_va_chu),
                        subtitle = stringResource(Res.string.content_info_ban_dich_ghi_o_trang_tung_bai),
                        icon = DesignRes.drawable.ic_hd_sutra,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_dip_le_ngay_nghi_le),
                        subtitle = stringResource(Res.string.content_info_bo_luat_lao_dong),
                        icon = DesignRes.drawable.ic_hd_festival,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_cau_moi_ngay),
                        subtitle = stringResource(Res.string.content_info_ca_dao_tuc_ngu),
                        icon = DesignRes.drawable.ic_sparkle,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_am_lich),
                        subtitle = stringResource(Res.string.content_info_thuat_toan_ho_ngoc_duc),
                        icon = DesignRes.drawable.ic_hd_calendar,
                        hasDivider = false,
                    )
                }
            }
            BasicText(
                text = stringResource(Res.string.content_info_thay_chu_sai),
                modifier = Modifier.padding(start = 4.dp, top = 16.dp, end = 4.dp),
                color = { c.textMuted },
                style = BodySmall,
            )
        }
        AppTopBar(
            title = stringResource(Res.string.content_info_noi_dung),
            onNavigateBack = { onIntent(ContentInfoIntent.NavigateBack) },
            isScrolled = isScrolled,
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

@Preview(widthDp = 360, heightDp = 980)
@Composable
private fun ContentInfoContentPreview() {
    Theme(isDark = false) { ContentInfoContent(state = previewContentInfoState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 980)
@Composable
private fun ContentInfoContentDarkPreview() {
    Theme(isDark = true) { ContentInfoContent(state = previewContentInfoState().copy(isChecking = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1800, fontScale = 2f)
@Composable
private fun ContentInfoContentLargeFontPreview() {
    Theme(isDark = false) { ContentInfoContent(state = previewContentInfoState(), onIntent = {}) }
}

private fun previewContentInfoState() = ContentInfoState(contentVersion = "1.0.3", updatedDate = "1/12/2026")
