package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_heart
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerListItemUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_category_empty
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_category_hint
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_category_minutes
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_add
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_remove
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_line
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_load_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_retry
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun PrayerCategoryContent(
    state: PrayerCategoryState,
    onIntent: (PrayerCategoryIntent) -> Unit,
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
                state.hasError -> ErrorCard(onRetry = { onIntent(PrayerCategoryIntent.Retry) })
                state.items.isEmpty() -> BasicText(
                    text = stringResource(Res.string.prayer_category_empty),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = { c.textMuted },
                    style = BodySmall,
                )
                else -> {
                    BasicText(
                        text = stringResource(Res.string.prayer_category_hint, state.items.size),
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
                                PrayerRow(
                                    item = item,
                                    hasDivider = index < state.items.lastIndex,
                                    onClick = { onIntent(PrayerCategoryIntent.NavigateToPrayer(item.prayerId)) },
                                    onToggleFavorite = { onIntent(PrayerCategoryIntent.ToggleFavorite(item.prayerId)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        AppTopBar(
            title = state.title,
            onNavigateBack = { onIntent(PrayerCategoryIntent.NavigateBack) },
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
private fun PrayerRow(
    item: PrayerListItemUiModel,
    hasDivider: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val c = LocalAppColors.current
    val subtitle = if (item.whenShort.isEmpty()) {
        stringResource(Res.string.prayer_category_minutes, item.minutes)
    } else {
        stringResource(Res.string.prayers_line, item.whenShort, stringResource(Res.string.prayer_category_minutes, item.minutes))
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
        FavoriteButton(title = item.title, isFavorite = item.isFavorite, onToggle = onToggleFavorite)
    }
}

@Composable
private fun FavoriteButton(
    title: String,
    isFavorite: Boolean,
    onToggle: () -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val isBouncing = LocalMotionLevel.current != MotionLevel.MINIMAL
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    val label = stringResource(if (isFavorite) Res.string.prayer_favorite_remove else Res.string.prayer_favorite_add, title)

    Box(
        modifier = Modifier
            .size(48.dp)
            .onClick(shape = CircleShape) {
                haptic(HapticToken.TOGGLE)
                if (isBouncing) {
                    scope.launch {
                        scale.snapTo(1.2f)
                        scale.animateTo(1f, tween(200))
                    }
                }
                onToggle()
            }
            .semantics {
                role = Role.Button
                selected = isFavorite
                contentDescription = label
            },
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .drawIcon(painterResource(DesignRes.drawable.ic_heart)) { if (isFavorite) c.accentRed else c.textFaint },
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
            .height(490.dp)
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
                text = stringResource(Res.string.prayers_load_failed),
                color = { c.textPrimary },
                style = BodyLargeBold,
            )
            AppTextButton(
                text = stringResource(Res.string.prayers_retry),
                onClick = onRetry,
            )
        }
    }
}

private fun previewCategoryState() = PrayerCategoryState(
    isLoading = false,
    title = "Mùng 1 và rằm",
    items = listOf(
        PrayerListItemUiModel("mung1_gia_tien", "Văn khấn mùng 1 (gia tiên)", "Sáng mùng 1", 3, true),
        PrayerListItemUiModel("ram_gia_tien", "Văn khấn rằm (gia tiên)", "Ngày rằm", 3, false),
        PrayerListItemUiModel("tho_cong_mung1", "Văn khấn Thổ Công mùng 1", "Sáng mùng 1", 2, false),
        PrayerListItemUiModel("than_tai_mung1", "Văn khấn Thần Tài mùng 1", "Sáng mùng 1", 2, true),
        PrayerListItemUiModel("tho_cong_ram", "Văn khấn Thổ Công ngày rằm", "Ngày rằm", 2, false),
        PrayerListItemUiModel("than_tai_ram", "Văn khấn Thần Tài ngày rằm", "Ngày rằm", 2, false),
        PrayerListItemUiModel("chung_sinh", "Văn khấn cúng chúng sinh", "Mùng 2 và 16", 4, false),
        PrayerListItemUiModel("dang_sao", "Văn khấn dâng sao giải hạn", "Tuỳ tháng", 5, false),
    ),
)

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerCategoryContentPreview() {
    Theme(isDark = false) { PrayerCategoryContent(state = previewCategoryState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerCategoryContentDarkPreview() {
    Theme(isDark = true) { PrayerCategoryContent(state = previewCategoryState(), onIntent = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun PrayerCategoryContentLargeFontPreview() {
    Theme(isDark = false) { PrayerCategoryContent(state = previewCategoryState(), onIntent = {}) }
}

@Preview(widthDp = 320, heightDp = 800)
@Composable
private fun PrayerCategoryContentLongTitlePreview() {
    Theme(isDark = false) {
        PrayerCategoryContent(
            state = previewCategoryState().copy(
                items = listOf(
                    PrayerListItemUiModel(
                        "long",
                        "Văn khấn lễ tạ đất đai, thổ công, long mạch sau khi làm nhà mới",
                        "Sau khi làm xong nhà",
                        6,
                        false,
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerCategoryContentLoadingPreview() {
    Theme(isDark = false) { PrayerCategoryContent(state = PrayerCategoryState(), onIntent = {}) }
}
