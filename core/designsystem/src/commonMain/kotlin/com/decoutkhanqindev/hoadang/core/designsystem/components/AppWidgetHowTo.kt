package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.widget_howto_android
import com.decoutkhanqindev.hoadang.core.designsystem.resources.widget_howto_iphone
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppWidgetHowTo(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    steps: List<String>,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            AppSegmentedTabs(
                options = listOf(
                    stringResource(Res.string.widget_howto_android),
                    stringResource(Res.string.widget_howto_iphone),
                ),
                selectedIndex = selectedIndex,
                onSelect = onSelect,
            )
            Column(
                modifier = Modifier.padding(start = 4.dp, top = 16.dp, end = 4.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.semantics(mergeDescendants = true) {},
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            modifier = Modifier
                                .widthIn(min = 18.dp)
                                .alignByBaseline(),
                            color = c.primaryMain,
                            style = Number26,
                        )
                        Text(
                            text = step,
                            modifier = Modifier.alignByBaseline(),
                            color = c.textPrimary,
                            style = BodyMediumMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppWidgetHowToSample() {
    AppWidgetHowTo(
        selectedIndex = 0,
        onSelect = {},
        steps = listOf(
            "Chạm và giữ chỗ trống trên màn hình chính",
            "Chọn Tiện ích",
            "Tìm Hoa Đăng, kéo widget ra",
        ),
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppWidgetHowToPreview() {
    AppPreviewBox { AppWidgetHowToSample() }
}

@Preview(widthDp = 360)
@Composable
private fun AppWidgetHowToDarkPreview() {
    AppPreviewBox(isDark = true) { AppWidgetHowToSample() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppWidgetHowToLargeFontPreview() {
    AppPreviewBox { AppWidgetHowToSample() }
}
