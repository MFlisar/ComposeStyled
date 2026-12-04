package com.michaelflisar.composestyled.ui.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.platform.Platform
import com.michaelflisar.composestyled.runtime.InternalComposeStyledApi
import com.michaelflisar.composestyled.runtime.LocalStyledContext
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledIcon
import com.michaelflisar.composestyled.ui.components.StyledIconButton
import com.michaelflisar.composestyled.ui.components.StyledTooltip
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledDialogDefaults
import com.michaelflisar.composestyled.ui.primitives.StyledText

@InternalComposeStyledApi
@Composable
fun DialogButton(
    button: StyledDialog.Button?,
    slot: StyledDialog.ActionSlot,
    context: StyledDialog.Context,
    modifier: Modifier = Modifier,
    autoPresentation: StyledDialog.ButtonPresentation = StyledDialog.ButtonPresentation.Text,
) {
    if (button == null) return
    CompositionLocalProvider(LocalStyledContext provides StyledDialog.ActionContext(context, slot)) {
        val icon = button.icon
        val useIcon = button.presentation == StyledDialog.ButtonPresentation.Icon ||
            (button.presentation == StyledDialog.ButtonPresentation.Auto &&
                autoPresentation == StyledDialog.ButtonPresentation.Icon && icon != null)
        if (useIcon) {
            val label = requireNotNull(button.label)
            val iconContent: @Composable () -> Unit = {
                StyledIcon(icon = requireNotNull(icon), contentDescription = label)
            }
            StyledTooltip(tooltip = { StyledText(label) }) {
                StyledIconButton(
                    onClick = button.onClick,
                    modifier = modifier,
                    enabled = button.enabled,
                    variant = button.variant,
                    content = iconContent,
                )
            }
        } else StyledButton(
            onClick = button.onClick,
            modifier = modifier,
            enabled = button.enabled,
            variant = button.variant,
            content = button.content,
        )
    }
}

@InternalComposeStyledApi
@Composable
fun DialogActions(
    buttons: StyledDialog.Buttons,
    context: StyledDialog.Context,
    neutralActionPlacement: StyledDialog.NeutralActionPlacement,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    positiveFirst: Boolean = false,
    itemSpacing: Dp = StyledTheme.spacing.small,
    rowSpacing: Dp = itemSpacing,
    stackPositiveFirst: Boolean = false,
) {
    if (buttons.isEmpty) return
    val hasThreeActions =
        buttons.positive != null && buttons.negative != null && buttons.neutral != null
    if (hasThreeActions) {
        val ios = StyledTheme.platform == Platform.IOS
        val actionOrder = if (ios) {
            listOf(
                StyledDialog.ActionSlot.Positive,
                StyledDialog.ActionSlot.Neutral,
                StyledDialog.ActionSlot.Negative,
            )
        } else {
            listOf(
                StyledDialog.ActionSlot.Positive,
                StyledDialog.ActionSlot.Negative,
                StyledDialog.ActionSlot.Neutral,
            )
        }
        if (vertical) {
            Column(modifier, verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
                actionOrder.forEach { slot ->
                    DialogButton(buttons.forSlot(slot), slot, context, Modifier.fillMaxWidth())
                }
            }
        } else {
            ThreeActionFlowRow(
                buttons = buttons,
                context = context,
                modifier = modifier,
                actionOrder = actionOrder,
                separateNeutral = neutralActionPlacement ==
                    StyledDialog.NeutralActionPlacement.Separate,
                itemSpacing = itemSpacing,
                rowSpacing = rowSpacing,
            )
        }
        return
    }

    val reverseFlow = !vertical && !positiveFirst && stackPositiveFirst
    val actions = when {
        vertical || positiveFirst -> listOf(
            StyledDialog.ActionSlot.Positive to buttons.positive,
            StyledDialog.ActionSlot.Neutral to buttons.neutral,
            StyledDialog.ActionSlot.Negative to buttons.negative,
        )
        reverseFlow -> listOf(
            StyledDialog.ActionSlot.Positive to buttons.positive,
            StyledDialog.ActionSlot.Negative to buttons.negative,
            StyledDialog.ActionSlot.Neutral to buttons.neutral,
        )
        else -> listOf(
            StyledDialog.ActionSlot.Neutral to buttons.neutral,
            StyledDialog.ActionSlot.Negative to buttons.negative,
            StyledDialog.ActionSlot.Positive to buttons.positive,
        )
    }
    if (vertical) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
            actions.forEach { (slot, button) ->
                DialogButton(button, slot, context, Modifier.fillMaxWidth())
            }
        }
    } else {
        val direction = LocalLayoutDirection.current
        val flowDirection = if (!reverseFlow) direction else when (direction) {
            LayoutDirection.Ltr -> LayoutDirection.Rtl
            LayoutDirection.Rtl -> LayoutDirection.Ltr
        }
        // Reverse the flow, not the content, so confirmation is trailing in a row and first when stacked.
        CompositionLocalProvider(LocalLayoutDirection provides flowDirection) {
            FlowRow(
                modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    itemSpacing, if (reverseFlow) Alignment.Start else Alignment.End,
                ),
                verticalArrangement = Arrangement.spacedBy(rowSpacing),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    actions.forEach { (slot, button) ->
                        DialogButton(button, slot, context)
                    }
                }
            }
        }
    }
}

@InternalComposeStyledApi
@Composable
private fun ThreeActionFlowRow(
    buttons: StyledDialog.Buttons,
    context: StyledDialog.Context,
    modifier: Modifier,
    actionOrder: List<StyledDialog.ActionSlot>,
    separateNeutral: Boolean,
    itemSpacing: Dp,
    rowSpacing: Dp,
) {
    val layoutDirection = LocalLayoutDirection.current
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            actionOrder.forEach { slot ->
                DialogButton(buttons.forSlot(slot), slot, context)
            }
        },
    ) { measurables, constraints ->
        val gap = itemSpacing.roundToPx()
        val rowGap = rowSpacing.roundToPx()
        val placeables = actionOrder.zip(
            measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) },
        ).toMap()
        val positive = placeables.getValue(StyledDialog.ActionSlot.Positive)
        val negative = placeables.getValue(StyledDialog.ActionSlot.Negative)
        val neutral = placeables.getValue(StyledDialog.ActionSlot.Neutral)
        val boundedWidth = constraints.maxWidth != Constraints.Infinity
        val pairWidth = negative.width + gap + positive.width
        val separateWidth = neutral.width + gap + pairWidth
        val useSeparate = separateNeutral && (
            !boundedWidth || separateWidth <= constraints.maxWidth
        )

        if (useSeparate) {
            val width = if (boundedWidth) constraints.maxWidth
            else constraints.constrainWidth(separateWidth)
            val height = constraints.constrainHeight(
                maxOf(positive.height, negative.height, neutral.height),
            )
            layout(width, height) {
                if (layoutDirection == LayoutDirection.Ltr) {
                    neutral.place(0, 0)
                    val pairStart = width - pairWidth
                    negative.place(pairStart, 0)
                    positive.place(pairStart + negative.width + gap, 0)
                } else {
                    neutral.place(width - neutral.width, 0)
                    positive.place(0, 0)
                    negative.place(positive.width + gap, 0)
                }
            }
        } else {
            val rows = mutableListOf<List<StyledDialog.ActionSlot>>()
            val currentRow = mutableListOf<StyledDialog.ActionSlot>()
            var currentRowWidth = 0
            var widestRow = 0
            actionOrder.forEach { slot ->
                val slotWidth = placeables.getValue(slot).width
                val nextWidth = currentRowWidth +
                    if (currentRow.isEmpty()) 0 else gap + slotWidth
                if (boundedWidth && currentRow.isNotEmpty() && nextWidth > constraints.maxWidth) {
                    rows += currentRow.toList()
                    widestRow = maxOf(widestRow, currentRowWidth)
                    currentRow.clear()
                    currentRowWidth = 0
                }
                if (currentRow.isNotEmpty()) currentRowWidth += gap
                currentRow += slot
                currentRowWidth += slotWidth
            }
            if (currentRow.isNotEmpty()) {
                rows += currentRow.toList()
                widestRow = maxOf(widestRow, currentRowWidth)
            }

            val width = if (boundedWidth) constraints.maxWidth
            else constraints.constrainWidth(widestRow)
            val contentHeight = rows.sumOf { row ->
                row.maxOf { placeables.getValue(it).height }
            } + rowGap * (rows.size - 1).coerceAtLeast(0)
            val height = constraints.constrainHeight(contentHeight)
            layout(width, height) {
                var y = 0
                rows.forEach { row ->
                    val rowWidth = row.sumOf { placeables.getValue(it).width } +
                        gap * (row.size - 1).coerceAtLeast(0)
                    val flowDirection = if (layoutDirection == LayoutDirection.Ltr) {
                        LayoutDirection.Rtl
                    } else {
                        LayoutDirection.Ltr
                    }
                    val visualOrder = if (flowDirection == LayoutDirection.Ltr) {
                        row
                    } else {
                        row.asReversed()
                    }
                    var x = if (flowDirection == LayoutDirection.Ltr) 0 else width - rowWidth
                    val rowHeight = row.maxOf { placeables.getValue(it).height }
                    visualOrder.forEach { slot ->
                        val placeable = placeables.getValue(slot)
                        placeable.place(x, y)
                        x += placeable.width + gap
                    }
                    y += rowHeight + rowGap
                }
            }
        }
    }
}

private fun StyledDialog.Buttons.forSlot(
    slot: StyledDialog.ActionSlot,
): StyledDialog.Button? = when (slot) {
    StyledDialog.ActionSlot.Positive -> positive
    StyledDialog.ActionSlot.Negative -> negative
    StyledDialog.ActionSlot.Neutral -> neutral
}
