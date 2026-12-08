package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLogo
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_envelope_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_list_bullets
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_star
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.components.LicensesSheet
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_chinh_sach_quyen_rieng_tu
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_danh_gia_app
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_gioi_thieu
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_giay_phep_ma_nguon_mo
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_gop_y_cho_app
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_gui_email_cho_nhom_lam_app
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_hoa_dang
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lich_am_le_viet
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_phien_ban
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun AboutContent(
    state: AboutState,
    onIntent: (AboutIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 230.dp,
                redY = 110.dp,
                redSize = 180.dp,
                blueX = (-110).dp,
                blueY = 360.dp,
                blueSize = 180.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, top = 72.dp, end = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(size = 84.dp)
            BasicText(
                text = stringResource(Res.string.about_hoa_dang),
                modifier = Modifier.padding(top = 14.dp),
                color = { c.textPrimary },
                style = HeadlineLarge,
            )
            BasicText(
                text = stringResource(Res.string.about_phien_ban, state.versionName, state.versionCode),
                modifier = Modifier.padding(top = 6.dp),
                color = { c.textMuted },
                style = BodySmall,
            )
            BasicText(
                text = stringResource(Res.string.about_lich_am_le_viet),
                modifier = Modifier.padding(start = 8.dp, top = 16.dp, end = 8.dp),
                color = { c.textBody },
                style = BodyMedium.merge(textAlign = TextAlign.Center),
            )
            AppGlass(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 56.dp),
                shape = RoundedCornerShape20dp,
            ) {
                Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 2.dp)) {
                    AppValueRow(
                        title = stringResource(Res.string.about_chinh_sach_quyen_rieng_tu),
                        onClick = { onIntent(AboutIntent.OpenPrivacyPolicy) },
                        icon = DesignRes.drawable.ic_shield_check,
                    )
                    AppValueRow(
                        title = stringResource(Res.string.about_gop_y_cho_app),
                        onClick = { onIntent(AboutIntent.OpenFeedbackEmail) },
                        subtitle = stringResource(Res.string.about_gui_email_cho_nhom_lam_app),
                        icon = DesignRes.drawable.ic_envelope_simple,
                    )
                    AppValueRow(
                        title = stringResource(Res.string.about_danh_gia_app),
                        onClick = { onIntent(AboutIntent.OpenStorePage) },
                        icon = DesignRes.drawable.ic_star,
                    )
                    AppValueRow(
                        title = stringResource(Res.string.about_giay_phep_ma_nguon_mo),
                        onClick = { onIntent(AboutIntent.ShowLicenses) },
                        icon = DesignRes.drawable.ic_list_bullets,
                        hasDivider = false,
                    )
                }
            }
        }
        AppTopBar(
            title = stringResource(Res.string.about_gioi_thieu),
            onNavigateBack = { onIntent(AboutIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        LicensesSheet(isVisible = state.showLicenses, onDismiss = { onIntent(AboutIntent.DismissLicenses) })
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AboutContentPreview() {
    Theme(isDark = false) { AboutContent(state = AboutState(versionName = "1.0.0", versionCode = "100"), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AboutContentLicensesPreview() {
    Theme(isDark = true) {
        AboutContent(state = AboutState(versionName = "1.0.0", versionCode = "100", showLicenses = true), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1300, fontScale = 2f)
@Composable
private fun AboutContentLargeFontPreview() {
    Theme(isDark = false) { AboutContent(state = AboutState(versionName = "1.0.0", versionCode = "100"), onIntent = {}) }
}
