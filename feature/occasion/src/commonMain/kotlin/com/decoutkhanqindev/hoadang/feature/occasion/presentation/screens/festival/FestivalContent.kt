package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.common.minutesLong
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppCheckRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppEmptyState
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.PrayerLinkUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalState
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res as OccasionRes
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_back
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_days_before_and
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_days_before_item
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_header_line
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_enable_notification
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_error
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_header_days
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_header_today
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_checked
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_keep
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_vegetarian
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_regular
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_prayer_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_prayer_minutes
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_reminder_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_retry
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_share
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_tips_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_title
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun FestivalContent(
    state: FestivalState,
    onIntent: (FestivalIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    toastState: AppToastState = rememberAppToastState(),
) {
    val c = LocalAppColors.current
    val bottomBarInset = LocalBottomBarInset.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 200 } }
    val header = state.header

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
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
        ) {
            when {
                state.isLoading -> LoadingSkeleton()
                state.hasError -> ErrorCard(onBack = { onIntent(FestivalIntent.NavigateBack) })
                header != null -> {
                    FestivalHeaderSection(header = header)
                    if (state.offerings.isNotEmpty() || state.hasVegetarianOption) {
                        OfferingsSection(
                            offerings = state.offerings,
                            hasVegetarianOption = state.hasVegetarianOption,
                            isVegetarian = state.isVegetarian,
                            onToggle = { onIntent(FestivalIntent.ToggleOffering(it)) },
                            onVariantChange = { onIntent(FestivalIntent.SelectOfferingVariant(it)) },
                            instanceDate = header.instanceDate,
                        )
                    }
                    if (state.prayers.isNotEmpty()) {
                        PrayersSection(
                            prayers = state.prayers,
                            onClick = { onIntent(FestivalIntent.NavigateToPrayer(it)) },
                        )
                    }
                    if (state.tips.isNotEmpty()) {
                        TipsSection(tips = state.tips)
                    }
                    ReminderSection(
                        isEnabled = state.isReminderEnabled,
                        daysBefore = state.reminderDaysBefore,
                        onToggle = { onIntent(FestivalIntent.ToggleReminder(it)) },
                    )
                }
            }
        }

        FestivalTopBar(
            title = if (isScrolled && header != null) header.name else stringResource(OccasionRes.string.occasion_title),
            isScrolled = isScrolled,
            onShare = { onIntent(FestivalIntent.ShareFestival) },
            onNavigateBack = { onIntent(FestivalIntent.NavigateBack) },
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomBarInset),
        )
    }
}

@Composable
private fun FestivalTopBar(
    title: String,
    isScrolled: Boolean,
    onShare: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    AppTopBar(
        title = title,
        onNavigateBack = onNavigateBack,
        isScrolled = isScrolled,
    ) {
        AppIconButton(
            icon = DesignRes.drawable.ic_share_network,
            contentDescription = stringResource(OccasionRes.string.occasion_share),
            onClick = onShare,
        )
    }
}

@Composable
private fun FestivalHeaderSection(header: FestivalHeaderUiModel) {
    val c = LocalAppColors.current
    val daysText = when (header.daysLeft) {
        0 -> stringResource(OccasionRes.string.occasion_header_today)
        else -> stringResource(OccasionRes.string.occasion_header_days, header.daysLeft)
    }
    val sealTint = if (header.daysLeft <= 30) AppGlassTint.RED else AppGlassTint.PRIMARY

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
        tint = AppGlassTint.RED,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BasicText(
                    text = stringResource(OccasionRes.string.occasion_header_line, header.category, header.lunarDateText).uppercase(),
                    color = { c.accentRedDeep },
                    style = LabelMediumSemiBold,
                )
                BasicText(text = header.name, color = { c.textPrimary }, style = HeadlineLarge)
                BasicText(text = header.weekdayName, color = { c.textBody }, style = BodyLargeSemiBold)
                if (header.summary.isNotEmpty()) {
                    BasicText(
                        text = header.summary,
                        color = { c.textBody },
                        style = BodyMedium,
                    )
                }
            }
            AppSeal(
                size = 72.dp,
                tint = sealTint,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BasicText(
                        text = header.daysLeft.toString(),
                        color = { if (sealTint == AppGlassTint.RED) c.accentRedDeep else c.primaryDeep },
                        style = Number30,
                    )
                    BasicText(
                        text = daysText,
                        color = { if (sealTint == AppGlassTint.RED) c.accentRedDeep else c.primaryDeep },
                        style = LabelSmallBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferingsSection(
    offerings: List<OfferingItemUiModel>,
    hasVegetarianOption: Boolean,
    isVegetarian: Boolean,
    onToggle: (Int) -> Unit,
    onVariantChange: (Boolean) -> Unit,
    instanceDate: LocalDate,
) {
    val c = LocalAppColors.current
    val checkedCount = offerings.count { it.isChecked }
    val totalCount = offerings.size

    SectionTitle(text = stringResource(OccasionRes.string.occasion_offerings_section))
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp)) {
            if (checkedCount > 0) {
                BasicText(
                    text = stringResource(OccasionRes.string.occasion_offerings_checked, checkedCount, totalCount),
                    color = { c.textMuted },
                    style = LabelLargeSemiBold,
                )
            }
            if (hasVegetarianOption) {
                AppSegmentedTabs(
                    options = listOf(
                        stringResource(OccasionRes.string.occasion_offerings_regular),
                        stringResource(OccasionRes.string.occasion_offerings_vegetarian),
                    ),
                    selectedIndex = if (isVegetarian) 1 else 0,
                    onSelect = { onVariantChange(it == 1) },
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }
            Column {
                offerings.forEachIndexed { index, item ->
                    AppCheckRow(
                        text = item.text,
                        subtitle = item.note,
                        isChecked = item.isChecked,
                        onCheckedChange = { onToggle(item.index) },
                        hasDivider = index < offerings.lastIndex,
                    )
                }
            }
            if (checkedCount > 0) {
                BasicText(
                    text = stringResource(OccasionRes.string.occasion_offerings_keep, instanceDate.day, instanceDate.month.number, instanceDate.year),
                    color = { c.textMuted },
                    style = LabelLargeSemiBold,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun PrayersSection(
    prayers: List<PrayerLinkUiModel>,
    onClick: (String) -> Unit,
) {
    AppSectionLabel(text = stringResource(OccasionRes.string.occasion_prayer_section))
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(vertical = 2.dp)) {
            prayers.forEachIndexed { index, prayer ->
                PrayerRow(
                    prayer = prayer,
                    onClick = { onClick(prayer.prayerId) },
                    hasDivider = index < prayers.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun PrayerRow(
    prayer: PrayerLinkUiModel,
    onClick: () -> Unit,
    hasDivider: Boolean,
) {
    val c = LocalAppColors.current
    val subtitle = stringResource(OccasionRes.string.occasion_prayer_minutes, prayer.minutes)

    AppRow(
        title = prayer.title,
        subtitle = subtitle,
        icon = DesignRes.drawable.ic_hd_scroll,
        hasDivider = hasDivider,
        modifier = Modifier.onClick(shape = RoundedCornerShape20dp, action = onClick),
    ) {
        Spacer(
            modifier = Modifier
                .padding(end = 10.dp)
                .size(20.dp)
                .drawIcon(painterResource(DesignRes.drawable.ic_caret_right)) { c.textFaint },
        )
    }
}

@Composable
private fun TipsSection(tips: List<String>) {
    val c = LocalAppColors.current
    SectionTitle(text = stringResource(OccasionRes.string.occasion_tips_section))
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            tips.forEach { tip ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Spacer(
                        modifier = Modifier
                            .size(18.dp)
                            .drawIcon(painterResource(DesignRes.drawable.ic_info)) { c.primaryMain },
                    )
                    BasicText(text = tip, color = { c.textBody }, style = BodyMedium)
                }
            }
        }
    }
}

@Composable
private fun ReminderSection(
    isEnabled: Boolean,
    daysBefore: List<Int>,
    onToggle: (Boolean) -> Unit,
) {
    val c = LocalAppColors.current
    val days = daysBefore.sortedDescending().map { stringResource(OccasionRes.string.occasion_days_before_item, it) }
    val daysText = when {
        days.isEmpty() -> null
        days.size == 1 -> days.single()
        else -> stringResource(OccasionRes.string.occasion_days_before_and, days.dropLast(1).joinToString(", "), days.last())
    }

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        AppSwitchRow(
            title = stringResource(OccasionRes.string.occasion_reminder_section),
            subtitle = daysText?.replaceFirstChar { it.uppercase() },
            icon = DesignRes.drawable.ic_bell_ringing,
            isChecked = isEnabled,
            onCheckedChange = onToggle,
            hasDivider = false,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = LocalAppColors.current
    BasicText(
        text = text,
        modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
        color = { c.textPrimary },
        style = TitleLarge,
    )
}

@Composable
private fun LoadingSkeleton() {
    val c = LocalAppColors.current
    val isShimmering = LocalMotionLevel.current == MotionLevel.FULL
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .shimmerLoading(backgroundColor = c.glass72, shape = RoundedCornerShape20dp, isEnable = isShimmering),
        )
    }
}

@Composable
private fun ErrorCard(onBack: () -> Unit) {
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
                text = stringResource(OccasionRes.string.occasion_error),
                color = { c.textPrimary },
                style = BodyLargeSemiBold,
            )
            AppTextButton(
                text = stringResource(OccasionRes.string.occasion_back),
                onClick = onBack,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun FestivalContentPreview() {
    Theme(isDark = false) {
        FestivalContent(state = previewFestivalState(), onIntent = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun FestivalContentDarkPreview() {
    Theme(isDark = true) {
        FestivalContent(state = previewFestivalState(), onIntent = {})
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun FestivalContentLargeFontPreview() {
    Theme(isDark = false) {
        FestivalContent(state = previewFestivalState(), onIntent = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun FestivalContentCheckedPreview() {
    Theme(isDark = false) {
        FestivalContent(state = previewFestivalState(checkedCount = 2), onIntent = {})
    }
}

private fun previewFestivalState(checkedCount: Int = 0): FestivalState {
    val offerings = listOf(
        OfferingItemUiModel(0, "Mũ ông Công, áo, hia (giấy)", "Một bộ cho mỗi vị", isChecked = checkedCount > 0),
        OfferingItemUiModel(1, "Cá chép", "Cá sống thả ở ao hồ sạch, hoặc cá giấy", isChecked = checkedCount > 1),
        OfferingItemUiModel(2, "Hương, hoa, nến, trầu cau", null, isChecked = checkedCount > 2),
        OfferingItemUiModel(3, "Mâm cỗ mặn: gà luộc, xôi, canh", "Chuyển sang mâm chay nếu nhà ăn chay", isChecked = checkedCount > 3),
        OfferingItemUiModel(4, "Rượu, nước, hoa quả", null, isChecked = checkedCount > 4),
    )
    return FestivalState(
        isLoading = false,
        header = FestivalHeaderUiModel(
            occasionId = "tet_ong_tao",
            category = "TẾT",
            name = "Tết ông Công ông Táo",
            summary = "Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm cúng trước giờ Ngọ.",
            instanceDate = LocalDate(2027, 1, 30),
            weekdayName = "Thứ Bảy, 30/1/2027",
            lunarDateText = "23 tháng Chạp",
            solarTermName = null,
            daysLeft = 53,
        ),
        hasVegetarianOption = true,
        isVegetarian = false,
        offerings = offerings,
        prayers = listOf(
            PrayerLinkUiModel("p1", "Văn khấn ông Công ông Táo", 4),
        ),
        tips = listOf(
            "Cúng trước 12 giờ trưa ngày 23 tháng Chạp.",
            "Thả cá ở nơi nước sạch, không thả cả túi ni lông.",
        ),
        isReminderEnabled = true,
        reminderDaysBefore = listOf(7, 1),
    )
}
