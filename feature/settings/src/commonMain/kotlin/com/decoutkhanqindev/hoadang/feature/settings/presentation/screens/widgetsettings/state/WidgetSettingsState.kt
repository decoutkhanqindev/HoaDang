package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state

import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.CountdownTargetUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextColorValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextSizeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetWideModeValue

data class WidgetSettingsState(
    val type: WidgetTypeValue = WidgetTypeValue.DAY_WIDE,
    val background: WidgetBackgroundValue = WidgetBackgroundValue.GLASS,
    val opacityPercent: Int = 60,
    val textColor: WidgetTextColorValue = WidgetTextColorValue.SYSTEM,
    val textSize: WidgetTextSizeValue = WidgetTextSizeValue.LARGE,
    val isEventLineVisible: Boolean = true,
    val wideMode: WidgetWideModeValue = WidgetWideModeValue.HOURS,
    val countdownTargetId: String = "",
    val countdownTargets: List<CountdownTargetUiModel> = emptyList(),
    val preview: WidgetRender? = null,
    val isIos: Boolean = false,
    val showHowTo: Boolean = false,
    val howToPlatformIndex: Int = 0,
)
