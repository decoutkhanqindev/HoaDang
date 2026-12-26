package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFavoriteButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_book_open_text
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_user
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number16
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraDetailUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraState
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_content_version
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_content_version_value
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_add
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_remove
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_load_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_parts
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_read
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_read_continue
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_reviewer
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_share
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_source
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_summary
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_summary_parts
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_translator
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutras_retry
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun SutraContent(
    state: SutraState,
    onIntent: (SutraIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    toastState: AppToastState = rememberAppToastState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val detail = state.detail
    val isReady = !state.isLoading && !state.hasError && detail != null

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 16.dp, top = 56.dp, end = 16.dp, bottom = 12.dp),
            ) {
                when {
                    state.isLoading -> LoadingSkeleton()
                    state.hasError || detail == null -> ErrorCard(onRetry = { onIntent(SutraIntent.Retry) })
                    else -> {
                        HeaderCard(detail = detail)
                        AppSectionLabel(
                            text = stringResource(Res.string.sutra_source),
                            modifier = Modifier.padding(top = 13.dp),
                        )
                        SourceGroup(detail = detail)
                        if (detail.parts.size >= 2) PartsCard(parts = detail.parts)
                    }
                }
            }
            if (isReady) {
                AppPrimaryButton(
                    text = stringResource(if (state.hasProgress) Res.string.sutra_read_continue else Res.string.sutra_read),
                    onClick = { onIntent(SutraIntent.NavigateToReader) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    icon = DesignRes.drawable.ic_book_open_text,
                )
            }
        }

        AppTopBar(
            title = "",
            onNavigateBack = { onIntent(SutraIntent.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            if (detail != null) {
                AppFavoriteButton(
                    isFavorite = state.isFavorite,
                    contentDescription = stringResource(
                        if (state.isFavorite) Res.string.sutra_favorite_remove else Res.string.sutra_favorite_add,
                        detail.title,
                    ),
                    onToggle = { onIntent(SutraIntent.ToggleFavorite) },
                    tint = c.textPrimary,
                    iconSize = 24.dp,
                )
                AppIconButton(
                    icon = DesignRes.drawable.ic_share_network,
                    contentDescription = stringResource(Res.string.sutra_share),
                    onClick = { onIntent(SutraIntent.ShareSutra) },
                )
            }
        }
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, end = 16.dp, bottom = if (isReady) 78.dp else 16.dp),
        )
    }
}

@Composable
private fun HeaderCard(detail: SutraDetailUiModel) {
    val c = LocalAppColors.current
    val summary = if (detail.parts.size >= 2) {
        stringResource(Res.string.sutra_summary_parts, detail.parts.size, detail.minutes)
    } else {
        stringResource(Res.string.sutra_summary, detail.minutes)
    }

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
        ) {
            if (detail.categoryName.isNotEmpty()) {
                BasicText(
                    text = detail.categoryName.uppercase(),
                    modifier = Modifier.padding(bottom = 4.dp),
                    color = { c.goldText },
                    style = Eyebrow,
                )
            }
            BasicText(
                text = detail.title,
                modifier = Modifier.semantics { heading() },
                color = { c.textPrimary },
                style = HeadlineLarge,
            )
            BasicText(text = summary, color = { c.textMuted }, style = BodyMediumSemiBold)
            if (detail.intro.isNotEmpty()) {
                BasicText(
                    text = detail.intro,
                    modifier = Modifier.padding(top = 10.dp),
                    color = { c.textBody },
                    style = BodyMedium,
                )
            }
        }
    }
}

@Composable
private fun SourceGroup(detail: SutraDetailUiModel) {
    val date = detail.contentDate
    val versionValue = when {
        detail.contentVersion.isEmpty() -> ""
        date == null -> detail.contentVersion
        else -> stringResource(Res.string.sutra_content_version_value, detail.contentVersion, solarDate(date))
    }
    val rows = listOf(
        Triple(DesignRes.drawable.ic_user, stringResource(Res.string.sutra_translator), detail.translator),
        Triple(DesignRes.drawable.ic_shield_check, stringResource(Res.string.sutra_reviewer), detail.reviewer),
        Triple(DesignRes.drawable.ic_info, stringResource(Res.string.sutra_content_version), versionValue),
    ).filter { it.third.isNotEmpty() }

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            rows.forEachIndexed { index, (icon, label, value) ->
                SourceRow(icon = icon, label = label, value = value, hasDivider = index < rows.lastIndex)
            }
        }
    }
}

@Composable
private fun SourceRow(
    icon: DrawableResource,
    label: String,
    value: String,
    hasDivider: Boolean,
) {
    val c = LocalAppColors.current
    AppRow(
        title = label,
        icon = icon,
        hasDivider = hasDivider,
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        BasicText(
            text = value,
            modifier = Modifier.widthIn(max = 150.dp),
            color = { c.textMuted },
            style = BodyMediumMedium.copy(textAlign = TextAlign.End),
        )
    }
}

@Composable
private fun PartsCard(parts: List<String>) {
    val c = LocalAppColors.current
    val numberWidth = with(LocalDensity.current) { (if (parts.size >= 10) 20 else 10).sp.toDp() }

    AppGlass(
        modifier = Modifier
            .padding(top = 14.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(
                text = stringResource(Res.string.sutra_parts),
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .semantics { heading() },
                color = { c.textPrimary },
                style = TitleLarge,
            )
            parts.forEachIndexed { index, part ->
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "${index + 1}",
                        modifier = Modifier.widthIn(min = numberWidth),
                        color = { c.textMuted },
                        style = Number16,
                    )
                    BasicText(text = part, color = { c.textPrimary }, style = BodyMediumMedium)
                }
            }
        }
    }
}

@Composable
private fun LoadingSkeleton() {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(208.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(174.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
    }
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
                text = stringResource(Res.string.sutra_load_failed),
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

private fun previewSutraState() = SutraState(
    isLoading = false,
    detail = SutraDetailUiModel(
        sutraId = "kinh_a_di_da",
        categoryName = "Kinh nhật tụng",
        title = "Kinh A Di Đà",
        minutes = 25,
        intro = "Đoạn giới thiệu mẫu, chữ thật lấy từ gói nội dung đã duyệt.",
        translator = "[tên người dịch]",
        reviewer = "[tên người duyệt]",
        contentVersion = "1.0.3",
        contentDate = LocalDate(2026, 12, 1),
        parts = listOf("Phần mẫu 1", "Phần mẫu 2", "Phần mẫu 3", "Phần mẫu 4", "Phần mẫu 5", "Phần mẫu 6", "Phần mẫu 7"),
    ),
    isFavorite = true,
)

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun SutraContentPreview() {
    Theme { SutraContent(state = previewSutraState(), onIntent = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun SutraContentLargeFontPreview() {
    Theme { SutraContent(state = previewSutraState().copy(hasProgress = true), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun SutraContentSinglePartPreview() {
    Theme {
        val state = previewSutraState()
        SutraContent(state = state.copy(detail = state.detail?.copy(parts = listOf("Phần mẫu 1"))), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun SutraContentLoadingPreview() {
    Theme { SutraContent(state = SutraState(), onIntent = {}) }
}
