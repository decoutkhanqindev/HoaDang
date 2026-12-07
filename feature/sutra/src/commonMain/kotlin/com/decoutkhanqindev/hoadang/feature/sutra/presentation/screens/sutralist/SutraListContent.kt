package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFavoriteButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraListItemUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListState
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_add
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_remove
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_list_empty
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_list_hint
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_minutes
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_minutes_parts
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_load_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_retry
import org.jetbrains.compose.resources.stringResource

@Composable
fun SutraListContent(
    state: SutraListState,
    onIntent: (SutraListIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    toastState: AppToastState = rememberAppToastState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 214.dp,
                redY = 96.dp,
                redSize = 200.dp,
                blueX = (-120).dp,
                blueY = 566.dp,
                blueSize = 250.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 62.dp, end = 16.dp, bottom = 24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            when {
                state.isLoading -> LoadingSkeleton()
                state.hasError -> ErrorCard(onRetry = { onIntent(SutraListIntent.Retry) })
                state.items.isEmpty() -> BasicText(
                    text = stringResource(Res.string.sutra_list_empty),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = { c.textMuted },
                    style = BodySmall,
                )
                else -> {
                    BasicText(
                        text = stringResource(Res.string.sutra_list_hint, state.items.size),
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
                        color = { c.textMuted },
                        style = BodySmall,
                    )
                    AppGlass(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape20dp,
                    ) {
                        Column(modifier = Modifier.padding(start = 17.dp, top = 3.dp, end = 5.dp, bottom = 3.dp)) {
                            state.items.forEachIndexed { index, item ->
                                SutraRow(
                                    item = item,
                                    hasDivider = index < state.items.lastIndex,
                                    onClick = { onIntent(SutraListIntent.NavigateToSutra(item.sutraId)) },
                                    onToggleFavorite = { onIntent(SutraListIntent.ToggleFavorite(item.sutraId)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        AppTopBar(
            title = state.title,
            onNavigateBack = { onIntent(SutraListIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Composable
private fun SutraRow(
    item: SutraListItemUiModel,
    hasDivider: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val c = LocalAppColors.current
    val subtitle = if (item.partCount >= 2) {
        stringResource(Res.string.sutra_minutes_parts, item.minutes, item.partCount)
    } else {
        stringResource(Res.string.sutra_minutes, item.minutes)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 61.dp)
            .bottomDivider(hasDivider),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .onClick(action = onClick)
                .semantics(mergeDescendants = true) { role = Role.Button }
                .padding(vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            BasicText(text = item.title, color = { c.textPrimary }, style = BodyLargeSemiBold)
            BasicText(
                text = subtitle,
                color = { c.textMuted },
                style = BodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AppFavoriteButton(
            isFavorite = item.isFavorite,
            contentDescription = stringResource(
                if (item.isFavorite) Res.string.sutra_favorite_remove else Res.string.sutra_favorite_add,
                item.title,
            ),
            onToggle = onToggleFavorite,
        )
    }
}

@Composable
private fun LoadingSkeleton() {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    Box(
        modifier = Modifier
            .padding(top = 26.dp)
            .fillMaxWidth()
            .height(550.dp)
            .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
    )
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    val c = LocalAppColors.current
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(
                text = stringResource(Res.string.sutras_load_failed),
                color = { c.textPrimary },
                style = BodyLargeBold,
            )
            AppTextButton(
                text = stringResource(Res.string.sutras_retry),
                onClick = onRetry,
            )
        }
    }
}

private fun previewListState() = SutraListState(
    isLoading = false,
    title = "Kinh nhật tụng",
    items = listOf(
        SutraListItemUiModel("kinh_a_di_da", "Kinh A Di Đà", 25, 7, true),
        SutraListItemUiModel("kinh_pho_mon", "Kinh Phổ Môn", 30, 1, false),
        SutraListItemUiModel("kinh_duoc_su", "Kinh Dược Sư", 45, 1, false),
        SutraListItemUiModel("kinh_dia_tang", "Kinh Địa Tạng", 90, 13, false),
        SutraListItemUiModel("kinh_vu_lan", "Kinh Vu Lan Báo Hiếu", 30, 1, false),
        SutraListItemUiModel("bat_nha_tam_kinh", "Bát Nhã Tâm Kinh", 3, 1, true),
        SutraListItemUiModel("kinh_sam_hoi", "Kinh sám hối", 40, 1, false),
        SutraListItemUiModel("pham_pho_hien", "Phẩm Phổ Hiền, Kinh Pháp Hoa", 35, 1, false),
        SutraListItemUiModel("pham_duoc_vuong", "Kinh Pháp Hoa, phẩm Dược Vương", 40, 1, false),
    ),
)

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraListContentPreview() {
    Theme(isDark = false) { SutraListContent(state = previewListState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraListContentDarkPreview() {
    Theme(isDark = true) { SutraListContent(state = previewListState(), onIntent = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun SutraListContentLargeFontPreview() {
    Theme(isDark = false) { SutraListContent(state = previewListState(), onIntent = {}) }
}

@Preview(widthDp = 320, heightDp = 800)
@Composable
private fun SutraListContentLongTitlePreview() {
    Theme(isDark = false) {
        SutraListContent(
            state = previewListState().copy(
                items = listOf(
                    SutraListItemUiModel("long", "Kinh Đại Phương Quảng Phật Hoa Nghiêm, phẩm Phổ Hiền Hạnh Nguyện", 60, 4, false),
                ),
            ),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraListContentLoadingPreview() {
    Theme(isDark = false) { SutraListContent(state = SutraListState(), onIntent = {}) }
}
