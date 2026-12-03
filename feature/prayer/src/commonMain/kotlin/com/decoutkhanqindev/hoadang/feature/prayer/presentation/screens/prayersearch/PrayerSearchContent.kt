package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppEmptyState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSearchField
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_back
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_magnifying_glass
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerSearchResultUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_search_count
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_search_empty_text
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_search_empty_title
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_by_category
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayers_search
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun PrayerSearchContent(
    state: PrayerSearchState,
    onIntent: (PrayerSearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    val hasFocused = rememberSaveable { mutableStateOf(false) }

    SideEffect(focusRequester) {
        if (!hasFocused.value) {
            hasFocused.value = true
            focusRequester.requestFocus()
        }
    }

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
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars).union(WindowInsets.ime))
                .padding(top = 4.dp, bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier.padding(start = 4.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIconButton(
                    icon = DesignRes.drawable.ic_caret_left,
                    contentDescription = stringResource(DesignRes.string.action_back),
                    onClick = { onIntent(PrayerSearchIntent.NavigateBack) },
                )
                AppSearchField(
                    query = state.query,
                    onQueryChange = { text ->
                        onIntent(if (text.isEmpty()) PrayerSearchIntent.ClearQuery else PrayerSearchIntent.ChangeQuery(text))
                    },
                    placeholder = stringResource(Res.string.prayers_search),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    onSearch = { keyboard?.hide() },
                )
            }

            when {
                state.query.isBlank() -> CategoryChips(
                    categories = state.categories,
                    onClick = { onIntent(PrayerSearchIntent.NavigateToCategory(it.categoryId)) },
                    modifier = Modifier.padding(start = 16.dp, top = 22.dp, end = 16.dp),
                )
                state.hasSearched && state.results.isEmpty() -> EmptyResults(
                    categories = state.categories,
                    onClick = { onIntent(PrayerSearchIntent.NavigateToCategory(it.categoryId)) },
                )
                state.results.isNotEmpty() -> Results(
                    results = state.results,
                    onClick = { result ->
                        focusManager.clearFocus()
                        keyboard?.hide()
                        onIntent(PrayerSearchIntent.NavigateToPrayer(result.prayerId))
                    },
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
    }
}

@Composable
private fun Results(
    results: List<PrayerSearchResultUiModel>,
    onClick: (PrayerSearchResultUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val match = SpanStyle(color = c.primaryDeep, fontWeight = FontWeight.Bold, background = c.surfaceTint)
    val scroll = painterResource(DesignRes.drawable.ic_hd_scroll)
    val caret = painterResource(DesignRes.drawable.ic_caret_right)

    Column(modifier = modifier) {
        BasicText(
            text = stringResource(Res.string.prayer_search_count, results.size),
            modifier = Modifier
                .padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            color = { c.textMuted },
            style = BodySmall,
        )
        AppGlass(
            modifier = Modifier.padding(horizontal = 16.dp),
            shape = RoundedCornerShape20dp,
        ) {
            LazyColumn(contentPadding = PaddingValues(horizontal = 17.dp, vertical = 3.dp)) {
                itemsIndexed(
                    items = results,
                    key = { _, result -> result.prayerId },
                    contentType = { _, _ -> "result" },
                ) { index, result ->
                    ResultRow(
                        title = highlight(result.title, result.matchRanges, match),
                        subtitle = result.subtitle,
                        hasDivider = index < results.lastIndex,
                        colors = c,
                        icon = scroll,
                        caret = caret,
                        onClick = { onClick(result) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRow(
    title: AnnotatedString,
    subtitle: String,
    hasDivider: Boolean,
    colors: AppColors,
    icon: Painter,
    caret: Painter,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .drawBehind {
                if (hasDivider) {
                    val y = size.height - 0.5.dp.toPx()
                    drawLine(colors.divider, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
            }
            .onClick(action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.size(24.dp).drawIcon(icon) { colors.primaryMain })
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            BasicText(text = title, color = { colors.textPrimary }, style = BodyLargeSemiBold)
            if (subtitle.isNotEmpty()) BasicText(text = subtitle, color = { colors.textMuted }, style = BodySmall)
        }
        Spacer(modifier = Modifier.size(20.dp).drawIcon(caret) { colors.textFaint })
    }
}

private fun highlight(title: String, ranges: List<IntRange>, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(title)
    ranges.forEach { range ->
        val end = (range.last + 1).coerceAtMost(title.length)
        if (range.first in 0 until end) addStyle(style, range.first, end)
    }
}

@Composable
private fun EmptyResults(
    categories: List<PrayerCategoryUiModel>,
    onClick: (PrayerCategoryUiModel) -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier
            .padding(start = 16.dp, top = 14.dp, end = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape24dp,
    ) {
        AppEmptyState(
            title = stringResource(Res.string.prayer_search_empty_title),
            text = stringResource(Res.string.prayer_search_empty_text),
            modifier = Modifier.padding(horizontal = 23.dp, vertical = 23.dp),
            art = {
                Spacer(
                    modifier = Modifier
                        .size(44.dp)
                        .drawIcon(painterResource(DesignRes.drawable.ic_magnifying_glass)) { c.primaryMain },
                )
            },
        ) {
            ChipFlow(categories = categories.take(6), onClick = onClick, isCentered = true)
        }
    }
}

@Composable
private fun CategoryChips(
    categories: List<PrayerCategoryUiModel>,
    onClick: (PrayerCategoryUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (categories.isNotEmpty()) {
            BasicText(text = stringResource(Res.string.prayers_by_category), color = { c.textPrimary }, style = TitleLarge)
        }
        ChipFlow(categories = categories, onClick = onClick, isCentered = false)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipFlow(
    categories: List<PrayerCategoryUiModel>,
    onClick: (PrayerCategoryUiModel) -> Unit,
    isCentered: Boolean,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, if (isCentered) Alignment.CenterHorizontally else Alignment.Start),
    ) {
        categories.forEach { category ->
            CategoryChip(name = category.name, onClick = { onClick(category) })
        }
    }
}

@Composable
private fun CategoryChip(
    name: String,
    onClick: () -> Unit,
) {
    val c = LocalAppColors.current

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .onClick(shape = RoundedCornerShape14dp, action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .requiredHeightIn(min = 38.dp)
                .appGlass(RoundedCornerShape14dp, blurRadius = 10.dp)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(text = name, color = { c.textBody }, style = BodySmallMedium, maxLines = 1)
        }
    }
}

private fun previewCategories() = listOf(
    PrayerCategoryUiModel("hang_thang", "Mùng 1 và rằm", 8, "moon"),
    PrayerCategoryUiModel("le_tet", "Tết", 10, "lantern"),
    PrayerCategoryUiModel("tiet_le", "Tiết lễ trong năm", 9, "festival"),
    PrayerCategoryUiModel("gio", "Giỗ", 3, "portrait"),
    PrayerCategoryUiModel("nha_cua", "Nhà cửa và làm ăn", 5, "house"),
    PrayerCategoryUiModel("gia_dinh", "Gia đình", 5, "family"),
    PrayerCategoryUiModel("than_linh", "Thần linh trong nhà", 4, "incense"),
    PrayerCategoryUiModel("di_le", "Đi lễ chùa, đình, đền", 6, "bell"),
)

private fun previewResultsState() = PrayerSearchState(
    query = "van khan ram",
    hasSearched = true,
    categories = previewCategories(),
    results = listOf(
        PrayerSearchResultUiModel("van_khan_ram", "Văn khấn rằm", "Mùng 1 và rằm · gia tiên", listOf(0..11)),
        PrayerSearchResultUiModel("van_khan_ram_gieng", "Văn khấn rằm tháng Giêng", "Tiết lễ trong năm", listOf(0..11)),
        PrayerSearchResultUiModel("van_khan_ram_7", "Văn khấn rằm tháng 7", "Tiết lễ trong năm · Vu Lan", listOf(0..11)),
        PrayerSearchResultUiModel("van_khan_than_tai_ram", "Văn khấn Thần Tài ngày rằm", "Thần linh trong nhà", listOf(0..8, 23..25)),
    ),
)

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerSearchContentPreview() {
    Theme(isDark = false) { PrayerSearchContent(state = previewResultsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerSearchContentDarkPreview() {
    Theme(isDark = true) { PrayerSearchContent(state = previewResultsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun PrayerSearchContentLargeFontPreview() {
    Theme(isDark = false) { PrayerSearchContent(state = previewResultsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerSearchContentEmptyPreview() {
    Theme(isDark = false) {
        PrayerSearchContent(
            state = PrayerSearchState(query = "xyz", hasSearched = true, categories = previewCategories()),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerSearchContentBlankPreview() {
    Theme(isDark = false) { PrayerSearchContent(state = PrayerSearchState(categories = previewCategories()), onIntent = {}) }
}
