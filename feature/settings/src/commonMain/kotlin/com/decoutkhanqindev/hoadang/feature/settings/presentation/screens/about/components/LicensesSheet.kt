package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_done
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_giay_phep_ma_nguon_mo
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_androidx
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_archivo
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_compose
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_compottie
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_haze
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_kermit
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_koin
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_kotlin
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_ktor
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_okio
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_lib_phosphor
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_license_apache
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_license_mit
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_license_ofl
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun LicensesSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(isVisible = isVisible, onDismissRequest = onDismiss, modifier = modifier) {
        AppSheetHeader(
            title = stringResource(Res.string.about_giay_phep_ma_nguon_mo),
            actionLabel = stringResource(DesignRes.string.action_done),
            onAction = onDismiss,
        )
        Column(
            modifier = Modifier
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp),
        ) {
            LicenseRow(Res.string.about_lib_kotlin, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_compose, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_androidx, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_koin, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_ktor, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_okio, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_kermit, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_haze, Res.string.about_license_apache)
            LicenseRow(Res.string.about_lib_compottie, Res.string.about_license_mit)
            LicenseRow(Res.string.about_lib_phosphor, Res.string.about_license_mit)
            LicenseRow(Res.string.about_lib_archivo, Res.string.about_license_ofl, hasDivider = false)
        }
    }
}

@Composable
private fun LicenseRow(name: StringResource, license: StringResource, hasDivider: Boolean = true) {
    AppRow(title = stringResource(name), subtitle = stringResource(license), hasDivider = hasDivider)
}
