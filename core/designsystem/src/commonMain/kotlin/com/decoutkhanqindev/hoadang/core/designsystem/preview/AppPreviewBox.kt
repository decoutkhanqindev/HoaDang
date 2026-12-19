package com.decoutkhanqindev.hoadang.core.designsystem.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.paper_backdrop
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape3dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape28dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppPreviewBox(
    content: @Composable ColumnScope.() -> Unit,
) {
    Theme {
        val c = LocalAppColors.current

        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Image(
                painter = painterResource(Res.drawable.paper_backdrop),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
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

@Composable
fun AppSheetPreviewBox(
    content: @Composable ColumnScope.() -> Unit,
) {
    Theme {
        val c = LocalAppColors.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.paper_backdrop),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .appGlass(shape = RoundedCornerTopShape28dp, fill = c.glass78)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 10.dp, bottom = 12.dp)
                        .size(width = 44.dp, height = 5.dp)
                        .background(c.handle, RoundedCornerShape3dp),
                )
                content()
            }
        }
    }
}
