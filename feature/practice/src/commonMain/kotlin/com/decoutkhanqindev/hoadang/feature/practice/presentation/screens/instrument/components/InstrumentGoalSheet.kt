package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.count
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.InstrumentViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentGoalState
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal_custom
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal_custom_label
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal_title
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstrumentGoalSheet(
    goal: InstrumentGoalState,
    onIntent: (InstrumentIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val customValue = goal.customText.toIntOrNull()
    val isValid = !goal.isCustom || (customValue != null && customValue in InstrumentViewModel.MIN_GOAL..InstrumentViewModel.MAX_GOAL)

    AppSheet(
        isVisible = goal.showSheet,
        onDismissRequest = { onIntent(InstrumentIntent.Goal.DismissGoalSheet) },
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.instrument_goal_title),
            actionLabel = stringResource(Res.string.instrument_done),
            onAction = { onIntent(InstrumentIntent.Goal.ConfirmGoal) },
            isActionEnabled = isValid,
        )
        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InstrumentViewModel.GOAL_PRESETS.forEach { preset ->
                AppChip(
                    text = count(preset),
                    isSelected = !goal.isCustom && goal.selected == preset,
                    onClick = { onIntent(InstrumentIntent.Goal.SelectGoal(preset)) },
                )
            }
            AppChip(
                text = stringResource(Res.string.instrument_goal_custom),
                isSelected = goal.isCustom,
                onClick = { onIntent(InstrumentIntent.Goal.SelectCustomGoal) },
            )
        }
        if (goal.isCustom) {
            AppTextField(
                label = stringResource(Res.string.instrument_goal_custom_label),
                value = goal.customText,
                onValueChange = { onIntent(InstrumentIntent.Goal.ChangeCustomGoal(it)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
            )
        }
        BasicText(
            text = stringResource(Res.string.instrument_goal_note),
            color = { c.textMuted },
            style = BodySmall,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 20.dp),
        )
    }
}
