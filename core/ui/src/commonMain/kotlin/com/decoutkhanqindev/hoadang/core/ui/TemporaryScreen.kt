package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors

// TODO: remove once every screen is built (build-plan M6, M7)
@Composable
fun TemporaryScreen(
    destination: NavKey,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    links: List<NavKey> = emptyList(),
    onOpen: (NavKey) -> Unit = {},
) {
    val c = LocalAppColors.current
    val title = destination::class.simpleName.orEmpty()
    val details = destination.toString()

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 212.dp,
                redY = (-60).dp,
                redSize = 230.dp,
                blueX = (-110).dp,
                blueY = 560.dp,
                blueSize = 240.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            AppTopBar(
                title = title,
                onNavigateBack = onNavigateBack,
            )
            if (details != title) {
                BasicText(
                    text = details,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    style = BodySmall.copy(color = c.textMuted),
                )
            }
            links.forEach { link ->
                AppTextButton(
                    text = link::class.simpleName.orEmpty(),
                    onClick = { onOpen(link) },
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    }
}
