package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.fold_collapse
import com.decoutkhanqindev.hoadang.core.designsystem.resources.fold_expand
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_down
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppFoldRow(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    contentColor: Color = LocalAppColors.current.textPrimary,
    mutedColor: Color = LocalAppColors.current.textMuted,
) {
    val c = LocalAppColors.current
    val rotation = animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = motionSpec(
            level = LocalMotionLevel.current,
            full = tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "FoldRotation",
    )
    val iconColor by animateColorAsState(
        targetValue = if (isExpanded) c.primaryMain else mutedColor,
        animationSpec = tween(AppMotion.DurationMillis.Quick),
        label = "FoldIconColor",
    )
    val actionLabel = stringResource(if (isExpanded) Res.string.fold_collapse else Res.string.fold_expand)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .bottomDivider()
            .onClick(action = onToggle)
            .semantics {
                role = Role.Button
                onClick(label = actionLabel) {
                    onToggle()
                    true
                }
            },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(text = title, color = contentColor, style = BodyLargeBold)
            if (subtitle != null) {
                Text(text = subtitle, color = mutedColor, style = BodySmall)
            }
        }
        Spacer(
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = rotation.value }
                .drawIcon(painterResource(Res.drawable.ic_caret_down)) { iconColor },
        )
    }
}

@Composable
private fun AppFoldRowSamples() {
    AppFoldRow(title = "Lễ vật", subtitle = "5 mục", isExpanded = false, onToggle = {})
    AppFoldRow(title = "Văn khấn", isExpanded = true, onToggle = {})
}

@Preview(widthDp = 360)
@Composable
private fun AppFoldRowPreview() {
    AppPreviewBox { AppFoldRowSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppFoldRowDarkPreview() {
    AppPreviewBox(isDark = true) { AppFoldRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppFoldRowLargeFontPreview() {
    AppPreviewBox { AppFoldRowSamples() }
}
