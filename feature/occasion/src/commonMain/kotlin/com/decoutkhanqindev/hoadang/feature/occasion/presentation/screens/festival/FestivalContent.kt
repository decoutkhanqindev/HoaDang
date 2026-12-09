package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival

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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.daysLeft
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppCheckRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.shimmerLoading
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_plus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_x
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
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
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.AddCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.FestivalHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.PrayerLinkUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalOfferingState
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalReminderState
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalState
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_back
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_category_yearly
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_days_before_and
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_days_before_item
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_error
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_header_days
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_header_line
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_header_today
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_add
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_add_confirm
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_add_subtitle
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_add_title
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_checked
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_keep
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_mine
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_name_count
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_name_label
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_name_placeholder
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_regular
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_remove
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_remove_confirm
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_remove_text
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_remove_title
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_vegetarian
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_prayer_minutes
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_prayer_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_reminder_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_share
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_tips_section
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_title
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res as OccasionRes

@Composable
fun FestivalContent(
    state: FestivalState,
    onIntent: (FestivalIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    toastState: AppToastState = rememberAppToastState(),
) {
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
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
        ) {
            when {
                state.isLoading -> LoadingSkeleton()
                state.hasError -> ErrorCard(onBack = { onIntent(FestivalIntent.Page.NavigateBack) })
                header != null -> {
                    FestivalHeaderSection(header = header)
                    OfferingsSection(
                        offering = state.offering,
                        instanceDate = header.instanceDate,
                        onIntent = onIntent,
                        modifier = Modifier.padding(top = 14.dp),
                    )
                    if (state.prayers.isNotEmpty()) {
                        PrayersSection(
                            prayers = state.prayers,
                            onClick = { onIntent(FestivalIntent.Page.NavigateToPrayer(it)) },
                            modifier = Modifier.padding(top = 18.dp),
                        )
                    }
                    if (state.tips.isNotEmpty()) {
                        TipsSection(tips = state.tips, modifier = Modifier.padding(top = 14.dp))
                    }
                    ReminderSection(
                        reminder = state.reminder,
                        onToggle = { onIntent(FestivalIntent.Reminder.ToggleReminder(it)) },
                        modifier = Modifier.padding(top = 14.dp),
                    )
                }
            }
        }

        FestivalTopBar(
            title = if (isScrolled && header != null) header.name else stringResource(OccasionRes.string.occasion_title),
            isScrolled = isScrolled,
            onShare = { onIntent(FestivalIntent.Page.ShareFestival) },
            onNavigateBack = { onIntent(FestivalIntent.Page.NavigateBack) },
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomBarInset),
        )
        AddOfferingSheet(offering = state.offering, onIntent = onIntent)
        RemoveOfferingSheet(offering = state.offering, onIntent = onIntent)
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
    val sealTint = if (header.daysLeft <= 30) AppGlassTint.RED else AppGlassTint.PRIMARY
    val sealColor = if (sealTint == AppGlassTint.RED) c.accentRedDeep else c.primaryDeep
    val eyebrow = header.categoryLabel
        ?.let { stringResource(OccasionRes.string.occasion_header_line, stringResource(it), header.lunarDateText) }
        ?: header.lunarDateText

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(text = eyebrow.uppercase(), color = { c.accentRedDeep }, style = LabelMediumSemiBold)
                    BasicText(
                        text = header.name,
                        modifier = Modifier.padding(top = 4.dp),
                        color = { c.textPrimary },
                        style = HeadlineLarge,
                    )
                    BasicText(
                        text = header.weekdayName,
                        modifier = Modifier.padding(top = 4.dp),
                        color = { c.textBody },
                        style = BodyLargeSemiBold,
                    )
                }
                AppSeal(
                    size = 72.dp,
                    tint = sealTint,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (header.daysLeft == 0) {
                            BasicText(
                                text = stringResource(OccasionRes.string.occasion_header_today),
                                color = { sealColor },
                                style = BodySmallBold,
                            )
                        } else {
                            BasicText(text = header.daysLeft.toString(), color = { sealColor }, style = Number30)
                            BasicText(
                                text = stringResource(OccasionRes.string.occasion_header_days),
                                color = { sealColor },
                                style = LabelSmallBold,
                            )
                        }
                    }
                }
            }
            if (header.summary.isNotEmpty()) {
                BasicText(
                    text = header.summary,
                    modifier = Modifier.padding(top = 12.dp),
                    color = { c.textBody },
                    style = BodyMedium,
                )
            }
        }
    }
}

@Composable
private fun OfferingsSection(
    offering: FestivalOfferingState,
    instanceDate: LocalDate,
    onIntent: (FestivalIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val items = offering.items
    val checkedCount = items.count { it.isChecked }

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    text = stringResource(OccasionRes.string.occasion_offerings_section),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    color = { c.textPrimary },
                    style = TitleLarge,
                )
                if (items.isNotEmpty()) {
                    BasicText(
                        text = stringResource(OccasionRes.string.occasion_offerings_checked, checkedCount, items.size),
                        color = { c.textMuted },
                        style = LabelLargeSemiBold,
                    )
                }
            }
            if (offering.hasVegetarianOption) {
                AppSegmentedTabs(
                    options = listOf(
                        stringResource(OccasionRes.string.occasion_offerings_regular),
                        stringResource(OccasionRes.string.occasion_offerings_vegetarian),
                    ),
                    selectedIndex = if (offering.isVegetarian) 1 else 0,
                    onSelect = { onIntent(FestivalIntent.Offering.SelectOfferingVariant(it == 1)) },
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                )
            }
            items.forEach { item ->
                OfferingRow(item = item, onIntent = onIntent)
            }
            AddOfferingRow(onClick = { onIntent(FestivalIntent.Offering.ShowAddOffering) })
            if (checkedCount > 0) {
                BasicText(
                    text = stringResource(OccasionRes.string.occasion_offerings_keep, instanceDate.day, instanceDate.month.number, instanceDate.year),
                    modifier = Modifier.padding(top = 8.dp),
                    color = { c.textMuted },
                    style = LabelLargeSemiBold,
                )
            }
        }
    }
}

@Composable
private fun OfferingRow(
    item: OfferingItemUiModel,
    onIntent: (FestivalIntent) -> Unit,
) {
    val c = LocalAppColors.current
    val customId = item.customId

    AppCheckRow(
        text = item.text,
        subtitle = if (customId != null) stringResource(OccasionRes.string.occasion_offerings_mine) else item.note,
        isChecked = item.isChecked,
        onCheckedChange = { onIntent(FestivalIntent.Offering.ToggleOffering(item.index)) },
    ) {
        if (customId != null) {
            AppIconButton(
                icon = DesignRes.drawable.ic_x,
                contentDescription = stringResource(OccasionRes.string.occasion_offerings_remove, item.text),
                onClick = { onIntent(FestivalIntent.Offering.ShowRemoveOffering(customId)) },
                tint = c.textFaint,
                iconSize = 18.dp,
            )
        }
    }
}

@Composable
private fun AddOfferingRow(onClick: () -> Unit) {
    val c = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .onClick(action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            Spacer(
                modifier = Modifier
                    .size(20.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_plus)) { c.primaryMain },
            )
        }
        BasicText(
            text = stringResource(OccasionRes.string.occasion_offerings_add),
            color = { c.primaryMain },
            style = BodyMediumBold,
        )
    }
}

@Composable
private fun AddOfferingSheet(
    offering: FestivalOfferingState,
    onIntent: (FestivalIntent) -> Unit,
) {
    AppSheet(
        isVisible = offering.showAddOffering,
        onDismissRequest = { onIntent(FestivalIntent.Offering.DismissAddOffering) },
    ) {
        AppSheetHeader(
            title = stringResource(OccasionRes.string.occasion_offerings_add_title),
            subtitle = stringResource(OccasionRes.string.occasion_offerings_add_subtitle),
            actionLabel = stringResource(OccasionRes.string.occasion_offerings_add_confirm),
            onAction = { onIntent(FestivalIntent.Offering.ConfirmAddOffering) },
            isActionEnabled = offering.newOfferingName.isNotBlank(),
        )
        AppTextField(
            label = stringResource(OccasionRes.string.occasion_offerings_name_label),
            value = offering.newOfferingName,
            onValueChange = { onIntent(FestivalIntent.Offering.ChangeOfferingName(it)) },
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
            placeholder = stringResource(OccasionRes.string.occasion_offerings_name_placeholder),
            hint = stringResource(
                OccasionRes.string.occasion_offerings_name_count,
                offering.newOfferingName.length,
                AddCustomOfferingUseCase.MAX_LENGTH,
            ),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        )
    }
}

@Composable
private fun RemoveOfferingSheet(
    offering: FestivalOfferingState,
    onIntent: (FestivalIntent) -> Unit,
) {
    AppConfirmSheet(
        isVisible = offering.showRemoveOffering,
        title = stringResource(OccasionRes.string.occasion_offerings_remove_title, offering.removingOffering?.text.orEmpty()),
        description = stringResource(OccasionRes.string.occasion_offerings_remove_text),
        confirmLabel = stringResource(OccasionRes.string.occasion_offerings_remove_confirm),
        onConfirm = { onIntent(FestivalIntent.Offering.ConfirmRemoveOffering) },
        onDismiss = { onIntent(FestivalIntent.Offering.DismissRemoveOffering) },
    )
}

@Composable
private fun PrayersSection(
    prayers: List<PrayerLinkUiModel>,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        AppSectionLabel(text = stringResource(OccasionRes.string.occasion_prayer_section))
        AppGlass(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape20dp,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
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
                .size(20.dp)
                .drawIcon(painterResource(DesignRes.drawable.ic_caret_right)) { c.textFaint },
        )
    }
}

@Composable
private fun TipsSection(
    tips: List<String>,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            BasicText(
                text = stringResource(OccasionRes.string.occasion_tips_section),
                modifier = Modifier.semantics { heading() },
                color = { c.textPrimary },
                style = TitleLarge,
            )
            Column(modifier = Modifier.padding(top = 6.dp)) {
                tips.forEach { tip ->
                    Row(
                        modifier = Modifier.padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Spacer(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                                .drawIcon(painterResource(DesignRes.drawable.ic_info)) { c.primaryMain },
                        )
                        BasicText(text = tip, color = { c.textBody }, style = BodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderSection(
    reminder: FestivalReminderState,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = reminder.daysBefore.sortedDescending().map { stringResource(OccasionRes.string.occasion_days_before_item, it) }
    val daysText = when {
        days.isEmpty() -> null
        days.size == 1 -> days.single()
        else -> stringResource(OccasionRes.string.occasion_days_before_and, days.dropLast(1).joinToString(", "), days.last())
    }

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            AppSwitchRow(
                title = stringResource(OccasionRes.string.occasion_reminder_section),
                subtitle = daysText?.replaceFirstChar { it.uppercase() },
                icon = DesignRes.drawable.ic_bell_ringing,
                isChecked = reminder.isEnabled,
                onCheckedChange = onToggle,
                hasDivider = false,
            )
        }
    }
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
        OfferingItemUiModel(-1, "Bánh chưng", null, isChecked = false, customId = 1L),
    )
    return FestivalState(
        isLoading = false,
        header = FestivalHeaderUiModel(
            occasionId = "tet_ong_tao",
            categoryLabel = OccasionRes.string.occasion_category_yearly,
            name = "Tết ông Công ông Táo",
            summary = "Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm cúng trước giờ Ngọ.",
            instanceDate = LocalDate(2027, 1, 30),
            weekdayName = "Thứ Bảy, 30/1/2027",
            lunarDateText = "23 tháng Chạp",
            solarTermName = null,
            daysLeft = 53,
        ),
        prayers = listOf(
            PrayerLinkUiModel("p1", "Văn khấn ông Công ông Táo", 4),
        ),
        tips = listOf(
            "Cúng trước 12 giờ trưa ngày 23 tháng Chạp.",
            "Thả cá ở nơi nước sạch, không thả cả túi ni lông.",
        ),
        offering = FestivalOfferingState(
            hasVegetarianOption = true,
            items = offerings,
        ),
        reminder = FestivalReminderState(isEnabled = true, daysBefore = listOf(7, 1)),
    )
}
