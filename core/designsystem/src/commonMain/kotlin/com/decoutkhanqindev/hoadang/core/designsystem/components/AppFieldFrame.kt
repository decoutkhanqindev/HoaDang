package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppFieldFrame(
    label: String,
    hint: String?,
    error: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val hasError = error != null

    var hadError by remember { mutableStateOf(hasError) }
    DisposableEffect(hasError) {
        if (hasError && !hadError) haptic(HapticToken.REJECT)
        hadError = hasError
        onDispose {}
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            modifier = Modifier
                .padding(start = 2.dp, end = 2.dp, bottom = 6.dp)
                .clearAndSetSemantics {},
            color = c.textMuted,
            style = LabelLargeSemiBold,
        )
        content()
        if (error != null) {
            Row(
                modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_info),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = c.statusDanger,
                )
                Text(text = error, color = c.statusDanger, style = LabelLargeSemiBold)
            }
        } else if (hint != null) {
            Text(
                text = hint,
                modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 6.dp),
                color = c.textMuted,
                style = LabelLarge,
            )
        }
    }
}
