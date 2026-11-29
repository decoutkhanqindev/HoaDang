package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_minus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_plus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.stepper_decrease
import com.decoutkhanqindev.hoadang.core.designsystem.resources.stepper_increase
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppStepper(
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    unit: String? = null,
    isDecreaseEnabled: Boolean = true,
    isIncreaseEnabled: Boolean = true,
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .appGlass(RoundedCornerShape16dp, blurRadius = 10.dp)
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppStepperButton(
            icon = Res.drawable.ic_minus,
            contentDescription = stringResource(Res.string.stepper_decrease),
            isEnabled = isDecreaseEnabled,
            onClick = onDecrease,
        )
        Row(
            modifier = Modifier.widthIn(min = 70.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = value, color = c.textPrimary, style = BodyLargeBold)
            if (unit != null) {
                Text(text = unit, color = c.textMuted, style = BodySmallMedium)
            }
        }
        AppStepperButton(
            icon = Res.drawable.ic_plus,
            contentDescription = stringResource(Res.string.stepper_increase),
            isEnabled = isIncreaseEnabled,
            onClick = onIncrease,
        )
    }
}

@Composable
private fun AppStepperButton(
    icon: DrawableResource,
    contentDescription: String,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    val haptic = LocalHaptic.current
    val currentOnClick by rememberUpdatedState(onClick)
    val isRepeating = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(48.dp)
            .pointerInput(isEnabled) {
                if (!isEnabled) return@pointerInput
                coroutineScope {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        isRepeating.value = false
                        val repeat = launch {
                            delay(300)
                            isRepeating.value = true
                            haptic(HapticToken.TOGGLE)
                            while (isActive) {
                                currentOnClick()
                                delay(100)
                            }
                        }
                        waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        repeat.cancel()
                    }
                }
            }
            .then(
                if (isEnabled) {
                    Modifier.onClick(shape = CircleShape) {
                        if (isRepeating.value) {
                            isRepeating.value = false
                        } else {
                            haptic(HapticToken.TOGGLE)
                            onClick()
                        }
                    }
                } else {
                    Modifier
                },
            )
            .dimmed(!isEnabled)
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
                if (!isEnabled) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = LocalAppColors.current.primaryMain,
        )
    }
}

@Composable
private fun AppStepperSamples() {
    AppStepper(value = "3", unit = " ngày", onDecrease = {}, onIncrease = {})
    AppStepper(value = "30", unit = " ngày", onDecrease = {}, onIncrease = {}, isIncreaseEnabled = false)
}

@Preview(widthDp = 360)
@Composable
private fun AppStepperPreview() {
    AppPreviewBox { AppStepperSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppStepperDarkPreview() {
    AppPreviewBox(isDark = true) { AppStepperSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppStepperLargeFontPreview() {
    AppPreviewBox { AppStepperSamples() }
}
