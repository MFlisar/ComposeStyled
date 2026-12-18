package com.michaelflisar.composestyled.ui.specials

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.UpdateStyledThemeLocals
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.runtime.InternalComposeStyledApi
import com.michaelflisar.composestyled.tokens.LocalStyledContentColor
import com.michaelflisar.composestyled.ui.primitives.StyledExpandIcon
import com.michaelflisar.composestyled.utils.ExpandState
import kotlinx.coroutines.flow.first

/**
 * Presentation options for a section with a clickable title and animated expandable content.
 * Create a style with [rememberStyledExpandableSectionStyle] or
 * [rememberPlainExpandableSectionStyle].
 */
object StyledExpandableSection {
    enum class IconPlacement {
        Left, Right, Hide
    }

    class Style(
        val iconPlacement: IconPlacement,
        val hideIconIfNotExpandable: Boolean,
        val contentPadding: PaddingValues,
        val shape: MutableState<Shape?>,
        val borderColor: MutableState<Color?>,
        val containerColor: MutableState<Color?>,
        val contentColor: MutableState<Color?>,
        val applyColorsToTitle: Boolean,
        val applyColorsToContent: Boolean,
        val headerPadding: PaddingValues = PaddingValues(),
    ) {
        internal fun getRootContainerColor(): Color? {
            return if (applyColorsToTitle && applyColorsToContent) {
                containerColor.value?.takeIf { it != Color.Unspecified }
            } else {
                null
            }
        }

        internal fun getRootContentColor(): Color? {
            return if (applyColorsToTitle && applyColorsToContent) {
                contentColor.value?.takeIf { it != Color.Unspecified }
            } else {
                null
            }
        }

        internal fun getTitleContainerColor(): Color? {
            return if (applyColorsToTitle) {
                containerColor.value?.takeIf { it != Color.Unspecified }
            } else {
                null
            }
        }

        internal fun getContentContainerColor(): Color? {
            return if (applyColorsToContent) {
                containerColor.value?.takeIf { it != Color.Unspecified }
            } else {
                null
            }
        }

        internal fun getTitleContentColor(): Color? {
            return if (applyColorsToTitle) {
                contentColor.value?.takeIf { it != Color.Unspecified }
            } else {
                null
            }
        }

        internal fun getContentContentColor(): Color? {
            return if (applyColorsToContent) {
                contentColor.value?.takeIf { it != Color.Unspecified }
            } else {
                null
            }
        }
    }
}

/**
 * Creates a section style with themed defaults and remembered shape/color state.
 * Controls icon placement, header and content padding, border, and whether colors
 * apply to title or content.
 */
@Composable
fun rememberStyledExpandableSectionStyle(
    iconPlacement: StyledExpandableSection.IconPlacement = StyledExpandableSection.IconPlacement.Left,
    hideIconIfNotExpandable: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(all = StyledTheme.padding.medium),
    headerPadding: PaddingValues = PaddingValues(all = StyledTheme.padding.medium),
    shape: Shape = StyledTheme.shapes.small,
    containerColor: Color = StyledTheme.colorScheme.surfaceVariant,
    contentColor: Color = StyledTheme.colorScheme.onSurfaceVariant,
    borderColor: Color = StyledTheme.colorScheme.outline,
    applyColorsToTitle: Boolean = true,
    applyColorsToContent: Boolean = false,
): StyledExpandableSection.Style {
    return rememberExpandableSectionStyle(
        iconPlacement = iconPlacement,
        hideIconIfNotExpandable = hideIconIfNotExpandable,
        contentPadding = contentPadding,
        headerPadding = headerPadding,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        applyColorsToTitle = applyColorsToTitle,
        applyColorsToContent = applyColorsToContent,
    )
}

/**
 * Creates a plain section style without a shared shape, border, or colors.
 * Icon placement and header/content padding remain configurable.
 */
@Composable
fun rememberPlainExpandableSectionStyle(
    iconPlacement: StyledExpandableSection.IconPlacement = StyledExpandableSection.IconPlacement.Left,
    hideIconIfNotExpandable: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(all = StyledTheme.padding.medium),
    headerPadding: PaddingValues = PaddingValues(all = StyledTheme.padding.medium),
): StyledExpandableSection.Style {
    return rememberExpandableSectionStyle(
        iconPlacement = iconPlacement,
        hideIconIfNotExpandable = hideIconIfNotExpandable,
        contentPadding = contentPadding,
        headerPadding = headerPadding,
        shape = null,
        containerColor = null,
        contentColor = null,
        borderColor = null,
        applyColorsToTitle = false,
        applyColorsToContent = false,
    )
}

@Composable
private fun rememberExpandableSectionStyle(
    iconPlacement: StyledExpandableSection.IconPlacement,
    hideIconIfNotExpandable: Boolean,
    contentPadding: PaddingValues,
    headerPadding: PaddingValues,
    shape: Shape?,
    containerColor: Color?,
    contentColor: Color?,
    borderColor: Color?,
    applyColorsToTitle: Boolean,
    applyColorsToContent: Boolean,
): StyledExpandableSection.Style {
    return StyledExpandableSection.Style(
        iconPlacement = iconPlacement,
        hideIconIfNotExpandable = hideIconIfNotExpandable,
        contentPadding = contentPadding,
        headerPadding = headerPadding,
        shape = remember(shape) { mutableStateOf(shape) },
        borderColor = remember(borderColor) { mutableStateOf(borderColor) },
        containerColor = remember(containerColor) { mutableStateOf(containerColor) },
        contentColor = remember(contentColor) { mutableStateOf(contentColor) },
        applyColorsToTitle = applyColorsToTitle,
        applyColorsToContent = applyColorsToContent
    )
}

/**
 * Displays a section whose expansion is managed by the [expanded] state. If omitted, a saveable
 * state initially set to `true` is remembered. The section toggles this state when clicked.
 * [onExpansionAnimationFinished] reports the settled state after an expansion or collapse.
 * Create [style] with [rememberStyledExpandableSectionStyle] or
 * [rememberPlainExpandableSectionStyle].
 *
 * For coordinated sections, use the controlled overload and derive [expanded] and [onToggle]
 * from [ExpandState.isExpanded] and [ExpandState.toggle]. Set [ExpandState.singleOnly] to keep
 * only one section expanded:
 *
 * ```kotlin
 * val id = 1
 * val expandState = rememberExpandState(singleOnly = true)
 * StyledExpandableSection(
 *     title = { StyledText("Details") },
 *     expanded = expandState.isExpanded(id),
 *     onToggle = { expandState.toggle(id) },
 * ) {
 *     StyledText("Section content")
 * }
 * ```
 */
@Composable
fun StyledExpandableSection(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    style: StyledExpandableSection.Style = rememberStyledExpandableSectionStyle(),
    expanded: MutableState<Boolean> = rememberSaveable { mutableStateOf(true) },
    canToggle: Boolean = true,
    info: (@Composable () -> Unit)? = null,
    onExpansionAnimationFinished: (expanded: Boolean) -> Unit = {},
    content: @Composable () -> Unit,
) {
    ExpandableSectionContent(
        title = title,
        modifier = modifier,
        style = style,
        expanded = expanded.value,
        canToggle = canToggle,
        info = info,
        onToggle = { expanded.value = !expanded.value },
        onExpansionAnimationFinished = onExpansionAnimationFinished,
        content = content
    )
}

/**
 * Displays a controlled expandable section. The caller supplies [expanded] and updates it in
 * [onToggle]. Use [onExpansionAnimationFinished] to observe the settled state after expansion or
 * collapse, including changes made outside [onToggle].
 * Create [style] with [rememberStyledExpandableSectionStyle] or
 * [rememberPlainExpandableSectionStyle].
 *
 * For coordinated sections, derive [expanded] from [ExpandState.isExpanded] and implement
 * [onToggle] with [ExpandState.toggle]. Set [ExpandState.singleOnly] to keep only one section
 * expanded:
 *
 * ```kotlin
 * val id = 1
 * val expandState = rememberExpandState(singleOnly = true)
 * StyledExpandableSection(
 *     title = { StyledText("Details") },
 *     expanded = expandState.isExpanded(id),
 *     onToggle = { expandState.toggle(id) },
 * ) {
 *     StyledText("Section content")
 * }
 * ```
 */
@Composable
fun StyledExpandableSection(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    style: StyledExpandableSection.Style = rememberStyledExpandableSectionStyle(),
    expanded: Boolean = true,
    canToggle: Boolean = true,
    info: (@Composable () -> Unit)? = null,
    onToggle: () -> Unit,
    onExpansionAnimationFinished: (expanded: Boolean) -> Unit = {},
    content: @Composable () -> Unit,
) {
    ExpandableSectionContent(
        title = title,
        modifier = modifier,
        style = style,
        expanded = expanded,
        canToggle = canToggle,
        info = info,
        onToggle = onToggle,
        onExpansionAnimationFinished = onExpansionAnimationFinished,
        content = content
    )
}

@OptIn(InternalComposeStyledApi::class)
@Composable
private fun ExpandableSectionContent(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    style: StyledExpandableSection.Style = rememberStyledExpandableSectionStyle(),
    expanded: Boolean = true,
    canToggle: Boolean = true,
    info: (@Composable () -> Unit)? = null,
    onToggle: () -> Unit,
    onExpansionAnimationFinished: (expanded: Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    val showExpandIcon = canToggle || !style.hideIconIfNotExpandable
    val sectionShape = style.shape.value
    val sectionBorderColor = style.borderColor.value
    val visibility = remember { MutableTransitionState(expanded) }
    visibility.targetState = expanded
    val lastReportedExpanded = remember { mutableStateOf(expanded) }
    val currentOnExpansionAnimationFinished by rememberUpdatedState(onExpansionAnimationFinished)

    LaunchedEffect(expanded) {
        val changed = expanded != lastReportedExpanded.value
        lastReportedExpanded.value = expanded
        if (changed) {
            snapshotFlow { visibility.isIdle && visibility.currentState == expanded }
                .first { it }
            withFrameNanos { }
            currentOnExpansionAnimationFinished(expanded)
        }
    }

    Column(
        modifier = modifier
            .then(
                if (sectionShape != null &&
                    sectionBorderColor != null &&
                    sectionBorderColor != Color.Unspecified
                ) {
                    Modifier.border(1.dp, sectionBorderColor, sectionShape)
                } else {
                    Modifier
                }
            )
            .then(sectionShape?.let { Modifier.clip(it) } ?: Modifier)
            .then(
                style.getRootContainerColor()?.let {
                    Modifier.background(it)
                } ?: Modifier
            )
    ) {
        UpdateStyledThemeLocals(
            textStyle = StyledTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (sectionBorderColor != null &&
                            sectionBorderColor != Color.Unspecified
                        ) {
                            Modifier
                        } else {
                            sectionShape?.let { Modifier.clip(it) } ?: Modifier
                        }
                    )
                    .then(
                        style.getTitleContainerColor()?.let {
                            Modifier.background(it)
                        } ?: Modifier
                    )
                    .clickable(canToggle) {
                        onToggle()
                    }
                    .padding(style.headerPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (style.iconPlacement == StyledExpandableSection.IconPlacement.Left && showExpandIcon) {
                    StyledExpandIcon(
                        expanded = expanded,
                        modifier = Modifier,
                        rotationDirection = StyledExpandIcon.RotationDirection.CounterClockwise,
                        color = style.getTitleContentColor() ?: LocalStyledContentColor.current
                    )
                    Spacer(modifier = Modifier.width(StyledTheme.padding.medium))
                }

                UpdateStyledThemeLocals(
                    contentColor = style.getTitleContentColor()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        title()
                    }
                    if (info != null) {
                        info()
                    }
                }

                if (style.iconPlacement == StyledExpandableSection.IconPlacement.Right && showExpandIcon) {
                    Spacer(modifier = Modifier.width(StyledTheme.padding.medium))
                    StyledExpandIcon(
                        expanded = expanded,
                        rotationDirection = StyledExpandIcon.RotationDirection.Clockwise,
                        color = style.getTitleContentColor() ?: LocalStyledContentColor.current
                    )
                }
            }
        }
        AnimatedVisibility(
            visibleState = visibility,
            modifier = Modifier.fillMaxWidth()
                .then(
                    style.getContentContainerColor()?.let {
                        Modifier.background(it)
                    } ?: Modifier
                )
        ) {
            UpdateStyledThemeLocals(
                contentColor = style.getContentContentColor()
            ) {
                Column(
                    modifier = Modifier.padding(style.contentPadding)
                ) {
                    content()
                }

            }
        }
    }
}