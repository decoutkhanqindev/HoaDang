package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLinkChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSearchStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.touchOutset
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bookmark_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.ReadingProgressUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraChipUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.sutraCategoryIcon
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasState
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_categories
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_category_count
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_favorites
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_in_progress
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_load_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_offline
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_reading_part
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_retry
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_search
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun SutrasContent(
    state: SutrasState,
    onIntent: (SutrasIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            AppSearchStub(
                label = stringResource(Res.string.sutras_search),
                onClick = { onIntent(SutrasIntent.NavigateToSearch) },
            )

            when {
                state.isLoading -> LoadingSkeleton()
                state.hasError -> ErrorCard(onRetry = { onIntent(SutrasIntent.Retry) })
                else -> {
                    state.inProgress?.let { progress ->
                        SectionTitle(text = stringResource(Res.string.sutras_in_progress))
                        InProgressRow(
                            progress = progress,
                            onClick = { onIntent(SutrasIntent.NavigateToReader(progress.contentId)) },
                        )
                    }
                    if (state.favorites.isNotEmpty()) {
                        SectionTitle(text = stringResource(Res.string.sutras_favorites))
                        FavoriteChips(
                            favorites = state.favorites,
                            onClick = { onIntent(SutrasIntent.NavigateToSutra(it.sutraId)) },
                        )
                    }
                    SectionTitle(text = stringResource(Res.string.sutras_categories))
                    CategoryGrid(
                        categories = state.categories,
                        onClick = { onIntent(SutrasIntent.NavigateToCategory(it.categoryId)) },
                    )
                    BasicText(
                        text = stringResource(Res.string.sutras_offline),
                        modifier = Modifier.padding(top = 18.dp),
                        color = { c.textMuted },
                        style = BodySmall,
                    )
                }
            }
        }

        AppTopBar(
            title = stringResource(Res.string.sutras_title),
            onNavigateBack = { onIntent(SutrasIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = LocalAppColors.current
    BasicText(
        text = text,
        modifier = Modifier
            .padding(top = 18.dp, bottom = 10.dp)
            .semantics { heading() },
        color = { c.textPrimary },
        style = TitleLarge.withHalo(),
    )
}

@Composable
private fun InProgressRow(
    progress: ReadingProgressUiModel,
    onClick: () -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        AppRow(
            title = progress.title,
            subtitle = stringResource(Res.string.sutras_reading_part, progress.partIndex + 1, progress.partCount),
            icon = DesignRes.drawable.ic_bookmark_simple,
            hasDivider = false,
            modifier = Modifier
                .heightIn(min = 60.dp)
                .onClick(shape = RoundedCornerShape20dp, action = onClick)
                .semantics(mergeDescendants = true) { role = Role.Button }
                .padding(horizontal = 17.dp, vertical = 3.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .size(20.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_caret_right)) { c.textFaint },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FavoriteChips(
    favorites: List<SutraChipUiModel>,
    onClick: (SutraChipUiModel) -> Unit,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .touchOutset(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        favorites.forEach { favorite ->
            AppLinkChip(text = favorite.title, onClick = { onClick(favorite) })
        }
    }
}

@Composable
private fun CategoryGrid(
    categories: List<SutraCategoryUiModel>,
    onClick: (SutraCategoryUiModel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { category ->
                    CategoryCard(
                        category = category,
                        onClick = { onClick(category) },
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
private fun CategoryCard(
    category: SutraCategoryUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val countText = stringResource(Res.string.sutras_category_count, category.count)

    Column(
        modifier = modifier
            .heightIn(min = 117.dp)
            .appGlass(RoundedCornerShape18dp)
            .onClick(shape = RoundedCornerShape18dp, action = onClick)
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = "${category.name}, $countText"
            }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Image(
            painter = painterResource(sutraCategoryIcon(category.iconKey)),
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = 7.dp)
                .size(28.dp),
        )
        BasicText(
            text = category.name,
            color = { c.textPrimary },
            style = TitleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        BasicText(text = countText, color = { c.textMuted }, style = LabelLarge)
    }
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
                .height(66.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape18dp, isEnable = isShimmering),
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

private fun previewSutrasState() = SutrasState(
    isLoading = false,
    inProgress = ReadingProgressUiModel("kinh_a_di_da", "Kinh A Di Đà", partIndex = 4, partCount = 7),
    favorites = listOf(
        SutraChipUiModel("bat_nha_tam_kinh", "Bát Nhã Tâm Kinh"),
        SutraChipUiModel("chu_dai_bi", "Chú Đại Bi"),
        SutraChipUiModel("kinh_a_di_da", "Kinh A Di Đà"),
    ),
    categories = listOf(
        SutraCategoryUiModel("kinh", "Kinh nhật tụng", 9, "book"),
        SutraCategoryUiModel("chu", "Chú", 5, "lotus"),
    ),
)

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutrasContentPreview() {
    Theme { SutrasContent(state = previewSutrasState(), onIntent = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun SutrasContentLargeFontPreview() {
    Theme { SutrasContent(state = previewSutrasState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutrasContentEmptyPreview() {
    Theme {
        SutrasContent(state = previewSutrasState().copy(inProgress = null, favorites = emptyList()), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SutrasContentLoadingPreview() {
    Theme { SutrasContent(state = SutrasState(), onIntent = {}) }
}
