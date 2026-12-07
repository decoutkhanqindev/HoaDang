package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppEmptyState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLinkChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSearchField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSearchResultRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.highlightMatches
import com.decoutkhanqindev.hoadang.core.designsystem.components.searchMatchStyle
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_back
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_magnifying_glass
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraSearchResultUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.sutraCategoryIcon
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchState
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_minutes
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_search_count
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_search_empty_text
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_search_empty_title
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_search_line
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_categories
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_search
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun SutraSearchContent(
    state: SutraSearchState,
    onIntent: (SutraSearchIntent) -> Unit,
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
                    onClick = { onIntent(SutraSearchIntent.NavigateBack) },
                )
                AppSearchField(
                    query = state.query,
                    onQueryChange = { text ->
                        onIntent(if (text.isEmpty()) SutraSearchIntent.ClearQuery else SutraSearchIntent.ChangeQuery(text))
                    },
                    placeholder = stringResource(Res.string.sutras_search),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    onSearch = { keyboard?.hide() },
                )
            }

            when {
                state.query.isBlank() -> CategoryChips(
                    categories = state.categories,
                    onClick = { onIntent(SutraSearchIntent.NavigateToCategory(it.categoryId)) },
                    modifier = Modifier.padding(start = 16.dp, top = 22.dp, end = 16.dp),
                )
                state.hasSearched && state.results.isEmpty() -> EmptyResults(
                    categories = state.categories,
                    onClick = { onIntent(SutraSearchIntent.NavigateToCategory(it.categoryId)) },
                )
                state.results.isNotEmpty() -> Results(
                    results = state.results,
                    onClick = { result ->
                        focusManager.clearFocus()
                        keyboard?.hide()
                        onIntent(SutraSearchIntent.NavigateToSutra(result.sutraId))
                    },
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
    }
}

@Composable
private fun Results(
    results: List<SutraSearchResultUiModel>,
    onClick: (SutraSearchResultUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val match = searchMatchStyle(c)
    val icons = mapOf(
        DesignRes.drawable.ic_hd_sutra to painterResource(DesignRes.drawable.ic_hd_sutra),
        DesignRes.drawable.ic_hd_scroll to painterResource(DesignRes.drawable.ic_hd_scroll),
    )
    val caret = painterResource(DesignRes.drawable.ic_caret_right)
    val subtitles = results.map { result ->
        val minutes = stringResource(Res.string.sutra_minutes, result.minutes)
        if (result.categoryName.isEmpty()) minutes else stringResource(Res.string.sutra_search_line, result.categoryName, minutes)
    }

    Column(modifier = modifier) {
        BasicText(
            text = stringResource(Res.string.sutra_search_count, results.size),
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
                    key = { _, result -> result.sutraId },
                    contentType = { _, _ -> "result" },
                ) { index, result ->
                    AppSearchResultRow(
                        title = highlightMatches(result.title, result.matchRanges, match),
                        subtitle = subtitles.getOrElse(index) { "" },
                        icon = icons.getValue(sutraCategoryIcon(result.iconKey)),
                        caret = caret,
                        colors = c,
                        hasDivider = index < results.lastIndex,
                        onClick = { onClick(result) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyResults(
    categories: List<SutraCategoryUiModel>,
    onClick: (SutraCategoryUiModel) -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier
            .padding(start = 16.dp, top = 14.dp, end = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape24dp,
    ) {
        AppEmptyState(
            title = stringResource(Res.string.sutra_search_empty_title),
            text = stringResource(Res.string.sutra_search_empty_text),
            modifier = Modifier.padding(horizontal = 23.dp, vertical = 23.dp),
            art = {
                Spacer(
                    modifier = Modifier
                        .size(44.dp)
                        .drawIcon(painterResource(DesignRes.drawable.ic_magnifying_glass)) { c.primaryMain },
                )
            },
        ) {
            ChipFlow(categories = categories, onClick = onClick, isCentered = true)
        }
    }
}

@Composable
private fun CategoryChips(
    categories: List<SutraCategoryUiModel>,
    onClick: (SutraCategoryUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (categories.isNotEmpty()) {
            BasicText(
                text = stringResource(Res.string.sutras_categories),
                modifier = Modifier.semantics { heading() },
                color = { c.textPrimary },
                style = TitleLarge,
            )
        }
        ChipFlow(categories = categories, onClick = onClick, isCentered = false)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipFlow(
    categories: List<SutraCategoryUiModel>,
    onClick: (SutraCategoryUiModel) -> Unit,
    isCentered: Boolean,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, if (isCentered) Alignment.CenterHorizontally else Alignment.Start),
    ) {
        categories.forEach { category ->
            AppLinkChip(text = category.name, onClick = { onClick(category) })
        }
    }
}

private fun previewCategories() = listOf(
    SutraCategoryUiModel("kinh", "Kinh nhật tụng", 9, "book"),
    SutraCategoryUiModel("chu", "Chú", 5, "lotus"),
)

private fun previewResultsState() = SutraSearchState(
    query = "chu dai bi",
    hasSearched = true,
    categories = previewCategories(),
    results = listOf(
        SutraSearchResultUiModel("chu_dai_bi", "Chú Đại Bi", "Chú", 6, "lotus", listOf(0..9)),
        SutraSearchResultUiModel("nghi_thuc_dai_bi", "Nghi thức trì Chú Đại Bi", "Kinh nhật tụng", 15, "book", listOf(14..23)),
    ),
)

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraSearchContentPreview() {
    Theme(isDark = false) { SutraSearchContent(state = previewResultsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraSearchContentDarkPreview() {
    Theme(isDark = true) { SutraSearchContent(state = previewResultsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun SutraSearchContentLargeFontPreview() {
    Theme(isDark = false) { SutraSearchContent(state = previewResultsState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraSearchContentEmptyPreview() {
    Theme(isDark = false) {
        SutraSearchContent(state = SutraSearchState(query = "xyz", hasSearched = true, categories = previewCategories()), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutraSearchContentBlankPreview() {
    Theme(isDark = false) { SutraSearchContent(state = SutraSearchState(categories = previewCategories()), onIntent = {}) }
}
