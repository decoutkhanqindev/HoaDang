package com.decoutkhanqindev.hoadang.core.designsystem.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppPreviewBox(
    isDark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Theme(isDark = isDark) {
        val c = LocalAppColors.current

        Box(
            modifier = Modifier.background(c.ground),
        ) {
            Image(
                painter = painterResource(Res.drawable.ill_lotus),
                contentDescription = null,
                modifier = Modifier
                    .size(220.dp)
                    .align(Alignment.TopEnd),
                colorFilter = ColorFilter.tint(c.lotusBlue),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}
