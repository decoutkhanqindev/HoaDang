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
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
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
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sparkle
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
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
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_nguon_theo_loai_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_noi_dung
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_soan_theo_khuon_co_truyen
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
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
        ) {
            AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
                Column(modifier = Modifier.padding(start = 17.dp, top = 16.dp, end = 17.dp, bottom = 17.dp)) {
                    BasicText(text = stringResource(Res.string.content_info_ban_noi_dung), color = { c.goldText }, style = Eyebrow)
                    BasicText(text = state.contentVersion, color = { c.textPrimary }, style = DisplayMedium)
                    if (state.updatedDate.isNotEmpty()) {
                        BasicText(
                            text = stringResource(Res.string.content_info_cap_nhat_ngay, state.updatedDate),
                            color = { c.textMuted },
                            style = BodySmall,
                        )
                    }
                    if (state.hasUpdateSource) {
                        AppSecondaryButton(
                            text = stringResource(Res.string.content_info_kiem_tra_cap_nhat),
                            onClick = { onIntent(ContentInfoIntent.CheckContentUpdate) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                            isEnabled = !state.isChecking,
                            isLoading = state.isChecking,
                            height = 48.dp,
                        )
                    }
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
                modifier = Modifier.padding(top = 18.dp),
            )
            AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
                Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
                    AppRow(
                        title = stringResource(Res.string.content_info_van_khan),
                        subtitle = stringResource(Res.string.content_info_soan_theo_khuon_co_truyen),
                        colorIcon = DesignRes.drawable.hd_scroll,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_kinh_va_chu),
                        subtitle = stringResource(Res.string.content_info_ban_dich_ghi_o_trang_tung_bai),
                        colorIcon = DesignRes.drawable.hd_sutra,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_dip_le_ngay_nghi_le),
                        subtitle = stringResource(Res.string.content_info_bo_luat_lao_dong),
                        colorIcon = DesignRes.drawable.hd_festival,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_cau_moi_ngay),
                        subtitle = stringResource(Res.string.content_info_ca_dao_tuc_ngu),
                        icon = DesignRes.drawable.ic_sparkle,
                    )
                    AppRow(
                        title = stringResource(Res.string.content_info_am_lich),
                        subtitle = stringResource(Res.string.content_info_thuat_toan_ho_ngoc_duc),
                        colorIcon = DesignRes.drawable.hd_calendar,
                        hasDivider = false,
                    )
                }
            }
            BasicText(
                text = stringResource(Res.string.content_info_thay_chu_sai),
                modifier = Modifier.padding(top = 11.dp),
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
    Theme { ContentInfoContent(state = previewContentInfoState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1800, fontScale = 2f)
@Composable
private fun ContentInfoContentLargeFontPreview() {
    Theme { ContentInfoContent(state = previewContentInfoState(), onIntent = {}) }
}

private fun previewContentInfoState() = ContentInfoState(contentVersion = "1.0.3", updatedDate = "1/12/2026")
