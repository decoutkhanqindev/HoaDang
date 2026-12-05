package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape22dp
import kotlinx.coroutines.delay

@Composable
fun AppReaderLoading(modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }

    if (isVisible) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp)
                .background(c.glass40, RoundedCornerTopShape22dp)
                .padding(22.dp)
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .width(180.dp)
                    .height(26.dp)
                    .background(c.glass72, RoundedCornerShape18dp),
            )
            repeat(5) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(c.glass72, RoundedCornerShape18dp),
                )
            }
        }
    }
}

@Composable
fun AppReaderError(
    text: String,
    retryText: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier
            .padding(start = 16.dp, top = 26.dp, end = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape18dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = text, color = c.textPrimary, style = BodyMediumSemiBold)
            AppTextButton(text = retryText, onClick = onRetry)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppReaderErrorPreview() {
    AppPreviewBox { AppReaderError(text = "Chưa mở được bài đọc", retryText = "Thử lại", onRetry = {}) }
}
