package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSearchStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_clock
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_incense
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_moon_full
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_tray
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_heart
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_magnifying_glass
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCardUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.RecentPrayerUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_by_category
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_count
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_favorites
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_line
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_load_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_read_days_ago
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_read_on
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_read_today
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_read_yesterday
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_recent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_retry
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_search
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_tab_festivals
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_tab_prayers
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_title
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun PrayersContent(
    state: PrayersState,
    onIntent: (PrayersIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val bottomBarInset = LocalBottomBarInset.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
        ) {
            AppSegmentedTabs(
                options = listOf(
                    stringResource(Res.string.prayers_tab_festivals),
                    stringResource(Res.string.prayers_tab_prayers),
                ),
                selectedIndex = 1,
                onSelect = { index -> if (index == 0) onIntent(PrayersIntent.NavigateToFestivals) },
            )
            AppSearchStub(
                label = stringResource(Res.string.prayers_search),
                onClick = { onIntent(PrayersIntent.NavigateToSearch) },
                modifier = Modifier.padding(top = 10.dp),
            )

            when {
                state.isLoading -> LoadingSkeleton()
                state.hasError -> ErrorCard(onRetry = { onIntent(PrayersIntent.Retry) })
                else -> {
                    if (state.favorites.isNotEmpty()) {
                        SectionTitle(text = stringResource(Res.string.prayers_favorites))
                        FavoriteGrid(
                            favorites = state.favorites,
                            onClick = { onIntent(PrayersIntent.NavigateToPrayer(it.prayerId, PrayersIntent.NavigateToPrayer.SOURCE_FAVORITE)) },
                        )
                    }
                    if (state.recent.isNotEmpty()) {
                        SectionTitle(text = stringResource(Res.string.prayers_recent))
                        RecentRows(
                            recent = state.recent,
                            onClick = { onIntent(PrayersIntent.NavigateToPrayer(it.prayerId, PrayersIntent.NavigateToPrayer.SOURCE_RECENT)) },
                        )
                    }
                    SectionTitle(text = stringResource(Res.string.prayers_by_category))
                    CategoryRows(
                        categories = state.categories,
                        onClick = { onIntent(PrayersIntent.NavigateToCategory(it.categoryId)) },
                    )
                }
            }
        }

        AppTopBar(
            title = stringResource(Res.string.prayers_title),
            isLarge = true,
            isScrolled = isScrolled,
        ) {
            AppIconButton(
                icon = DesignRes.drawable.ic_magnifying_glass,
                contentDescription = stringResource(Res.string.prayers_search),
                onClick = { onIntent(PrayersIntent.NavigateToSearch) },
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = LocalAppColors.current
    BasicText(
        text = text,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp),
        color = { c.textPrimary },
        style = TitleLarge.withHalo(),
    )
}

@Composable
private fun FavoriteGrid(
    favorites: List<PrayerCardUiModel>,
    onClick: (PrayerCardUiModel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        favorites.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { favorite ->
                    FavoriteCard(
                        favorite = favorite,
                        onClick = { onClick(favorite) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    favorite: PrayerCardUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .heightIn(min = 114.dp)
            .appGlass(RoundedCornerShape18dp)
            .onClick(shape = RoundedCornerShape18dp, action = onClick)
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = "${favorite.title}, ${favorite.categoryName}"
            }
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Spacer(
            modifier = Modifier
                .size(20.dp)
                .drawIcon(painterResource(DesignRes.drawable.ic_heart)) { c.accentRed },
        )
        BasicText(text = favorite.title, color = { c.textPrimary }, style = BodyMediumBold)
        BasicText(
            text = favorite.categoryName,
            color = { c.textMuted },
            style = LabelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RecentRows(
    recent: List<RecentPrayerUiModel>,
    onClick: (RecentPrayerUiModel) -> Unit,
) {
    GroupGlass {
        recent.forEachIndexed { index, item ->
            AppRow(
                title = item.title,
                subtitle = stringResource(Res.string.prayers_line, readLabel(item.readDaysAgo, item.readDate), item.categoryName),
                icon = DesignRes.drawable.ic_clock,
                hasDivider = index < recent.lastIndex,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .onClick(action = { onClick(item) })
                    .semantics(mergeDescendants = true) { role = Role.Button },
            ) {
                Caret()
            }
        }
    }
}

@Composable
private fun CategoryRows(
    categories: List<PrayerCategoryUiModel>,
    onClick: (PrayerCategoryUiModel) -> Unit,
) {
    val c = LocalAppColors.current

    GroupGlass {
        categories.forEachIndexed { index, category ->
            AppRow(
                title = category.name,
                icon = categoryMedalIcon(category.iconKey),
                colorIcon = categoryColorIcon(category.iconKey),
                hasDivider = index < categories.lastIndex,
                minHeight = 52.dp,
                modifier = Modifier
                    .onClick(action = { onClick(category) })
                    .semantics(mergeDescendants = true) { role = Role.Button },
            ) {
                BasicText(
                    text = stringResource(Res.string.prayers_count, category.count),
                    color = { c.textMuted },
                    style = BodyMediumMedium,
                )
                Caret()
            }
        }
    }
}

@Composable
private fun GroupGlass(content: @Composable () -> Unit) {
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            content()
        }
    }
}

@Composable
private fun Caret() {
    val c = LocalAppColors.current
    Spacer(
        modifier = Modifier
            .size(20.dp)
            .drawIcon(painterResource(DesignRes.drawable.ic_caret_right)) { c.textFaint },
    )
}

@Composable
private fun readLabel(daysAgo: Int, date: LocalDate): String = when {
    daysAgo <= 0 -> stringResource(Res.string.prayers_read_today)
    daysAgo == 1 -> stringResource(Res.string.prayers_read_yesterday)
    daysAgo < 7 -> stringResource(Res.string.prayers_read_days_ago, daysAgo)
    else -> stringResource(Res.string.prayers_read_on, date.day, date.month.ordinal + 1)
}

private fun categoryColorIcon(iconKey: String): DrawableResource? = when (iconKey) {
    "moon" -> DesignRes.drawable.hd_moon_full
    "lantern", "tet", "sparkle" -> DesignRes.drawable.hd_tray
    "festival" -> DesignRes.drawable.hd_festival
    "portrait" -> DesignRes.drawable.hd_portrait
    "house", "shield", "family", "heart" -> null
    "incense" -> DesignRes.drawable.hd_incense
    "bell", "pagoda" -> DesignRes.drawable.hd_bell
    else -> DesignRes.drawable.hd_scroll
}

private fun categoryMedalIcon(iconKey: String): DrawableResource? = when (iconKey) {
    "house", "shield" -> DesignRes.drawable.ic_shield_check
    "family", "heart" -> DesignRes.drawable.ic_heart
    else -> null
}

@Composable
private fun LoadingSkeleton() {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    Column(
        modifier = Modifier.padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape18dp, isEnable = isShimmering),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
    }
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    val c = LocalAppColors.current
    AppGlass(
        modifier = Modifier
            .padding(top = 22.dp)
            .fillMaxWidth(),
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

private fun previewPrayersState() = PrayersState(
    isLoading = false,
    favorites = listOf(
        PrayerCardUiModel("van_khan_mung1", "Văn khấn mùng 1", "Mùng 1 và rằm"),
        PrayerCardUiModel("van_khan_than_tai", "Văn khấn Thần Tài", "Thần linh trong nhà"),
    ),
    recent = listOf(
        RecentPrayerUiModel("van_khan_gio_thuong", "Văn khấn giỗ thường", "Giỗ", LocalDate(2026, 12, 7), 1),
    ),
    categories = listOf(
        PrayerCategoryUiModel("hang_thang", "Mùng 1 và rằm", 8, "moon"),
        PrayerCategoryUiModel("le_tet", "Tết", 10, "lantern"),
        PrayerCategoryUiModel("tiet_le", "Tiết lễ trong năm", 9, "festival"),
        PrayerCategoryUiModel("gio", "Giỗ", 3, "portrait"),
        PrayerCategoryUiModel("nha_cua", "Nhà cửa và làm ăn", 5, "house"),
        PrayerCategoryUiModel("gia_dinh", "Gia đình", 5, "family"),
        PrayerCategoryUiModel("than_linh", "Thần linh trong nhà", 4, "incense"),
        PrayerCategoryUiModel("di_le", "Đi lễ chùa, đình, đền", 6, "bell"),
    ),
)

@Preview(widthDp = 360, heightDp = 1000)
@Composable
private fun PrayersContentPreview() {
    Theme { PrayersContent(state = previewPrayersState(), onIntent = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun PrayersContentLargeFontPreview() {
    Theme { PrayersContent(state = previewPrayersState(), onIntent = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun PrayersContentEmptyPreview() {
    Theme { PrayersContent(state = previewPrayersState().copy(favorites = emptyList(), recent = emptyList()), onIntent = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun PrayersContentLoadingPreview() {
    Theme { PrayersContent(state = PrayersState(), onIntent = {}) }
}
