package com.michaelflisar.composestyled.foundation.layout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt
import com.michaelflisar.composestyled.UpdateStyledThemeLocals
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.platform.SystemBarStyleEffect
import com.michaelflisar.composestyled.platform.systemBarIconStyleFor
import com.michaelflisar.composestyled.runtime.InternalComposeStyledApi
import com.michaelflisar.composestyled.ui.components.StyledCenterAlignedTopBar
import com.michaelflisar.composestyled.ui.components.StyledExpandableTopBar
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledDialogDefaults
import com.michaelflisar.composestyled.ui.components.StyledSurface
import com.michaelflisar.composestyled.ui.components.StyledTopBar
import com.michaelflisar.composestyled.ui.state.rememberStyledExpandableTopBarScrollBehavior
import com.michaelflisar.composestyled.ui.internal.DialogActions
import com.michaelflisar.composestyled.ui.internal.DialogButton
import com.michaelflisar.composestyled.ui.internal.DIALOG_VISIBILITY_ANIMATION_DURATION_MILLIS
import com.michaelflisar.composestyled.ui.internal.DialogScrimEffect
import com.michaelflisar.composestyled.ui.internal.LocalStyledDialogEnterAnimationEnabled
import com.michaelflisar.composestyled.ui.internal.edgeToEdgeDialogProperties
import com.michaelflisar.composestyled.ui.internal.dialogInput

@InternalComposeStyledApi
abstract class FoundationDialog : StyledDialog.Implementation {

    protected abstract val verticalAlertActions: Boolean
    protected abstract val fullscreenActionsInToolbar: Boolean
    protected open val centeredTitle: Boolean = false
    protected open val positiveActionFirst: Boolean = false
    protected open val presentationMapping: (StyledDialog.ActionSlot) -> StyledDialog.ButtonPresentation =
        { StyledDialog.ButtonPresentation.Text }
    protected open val alertPadding: Dp
        @Composable get() = StyledTheme.spacing.large
    protected open val alertTitleSpacing: Dp
        @Composable get() = StyledTheme.spacing.medium
    protected open val alertActionSpacing: Dp
        @Composable get() = StyledTheme.spacing.medium
    protected open val actionSpacing: Dp
        @Composable get() = StyledTheme.spacing.small
    protected open val actionRowSpacing: Dp
        @Composable get() = actionSpacing
    protected open val stackPositiveActionFirst: Boolean = false
    /** Gap between scrolled sheet content and actions in a fixed bottom-sheet footer. */
    protected open val sheetFooterTopPadding: Dp
        @Composable get() = StyledTheme.spacing.large
    protected open val alertTitleStyle: TextStyle
        @Composable get() = StyledTheme.typography.titleLarge
    protected open val containerColor: Color
        @Composable get() = StyledTheme.colorScheme.surface
    protected open val fullscreenContainerColor: Color
        @Composable get() = containerColor
    protected open val modalScrimAlpha: Float? = null

    @Composable
    @OptIn(InternalComposeStyledApi::class)
    final override fun Render(
        style: StyledDialog.Style,
        onDismissRequest: () -> Unit,
        onDismissRequestWithoutAnimation: () -> Unit,
        modifier: Modifier,
        properties: StyledDialog.Properties,
        title: (@Composable () -> Unit)?,
        buttons: StyledDialog.Buttons,
        neutralActionPlacement: StyledDialog.NeutralActionPlacement,
        visible: Boolean,
        isVisible: () -> Boolean,
        content: @Composable ColumnScope.(PaddingValues) -> Unit,
    ) {
        val defaults = StyledDialogDefaults.defaults
        val toolbarExpanded = rememberSaveable { mutableStateOf(false) }
        val toolbarExpansionProgress = remember {
            mutableFloatStateOf(if (toolbarExpanded.value) 1f else 0f)
        }
        val toolbarDragTravelPx = remember { mutableFloatStateOf(1f) }
        val toolbarDragging = remember { mutableStateOf(false) }
        val toolbarExpansion = (style as? StyledDialog.Style.ToolbarDialog)?.expandToFullScreen
        val canExpandToolbar = toolbarExpansion is StyledDialog.ExpandToFullScreen.Enabled
        val canExitToolbarFullscreen =
            (toolbarExpansion as? StyledDialog.ExpandToFullScreen.Enabled)?.allowExit != false
        LaunchedEffect(canExpandToolbar) {
            if (!canExpandToolbar) toolbarExpanded.value = false
        }
        LaunchedEffect(canExpandToolbar, toolbarExpanded.value, toolbarDragging.value) {
            if (!canExpandToolbar) {
                toolbarExpansionProgress.floatValue = 0f
            } else if (!toolbarDragging.value) {
                animate(
                    initialValue = toolbarExpansionProgress.floatValue,
                    targetValue = if (toolbarExpanded.value) 1f else 0f,
                    animationSpec = tween(DIALOG_VISIBILITY_ANIMATION_DURATION_MILLIS),
                ) { value, _ -> toolbarExpansionProgress.floatValue = value }
            }
        }
        val toggleToolbarExpansion = { toolbarExpanded.value = !toolbarExpanded.value }
        if (style is StyledDialog.Style.FloatingWindow) {
            val initialSize = style.initialSize ?: defaults.floatingInitialSize
            val minSize = style.minSize ?: defaults.floatingMinSize
            FoundationFloatingDialog(
                onDismissRequest = onDismissRequest,
                modifier = modifier,
                properties = properties,
                style = style,
                initialSize = initialSize,
                minSize = minSize,
                initiallyMinimized = style.initiallyMinimized,
                shape = style.shape ?: defaults.shape,
                edgeMargin = style.edgeMargin ?: defaults.edgeMargin,
                containerColor = containerColor,
                title = title,
                buttons = buttons,
                positiveActionFirst = positiveActionFirst,
                actionSpacing = actionSpacing,
                actionRowSpacing = actionRowSpacing,
                stackPositiveActionFirst = stackPositiveActionFirst,
                neutralActionPlacement = neutralActionPlacement,
                content = content,
            )
            return
        }
        val shape: Shape
        val maxWidth: Dp
        val maxHeightFraction: Float
        val edgeMargin: Dp
        when (style) {
            is StyledDialog.Style.Dialog -> {
                shape = style.shape ?: defaults.shape
                maxWidth = style.maxWidth ?: defaults.maxWidth
                maxHeightFraction = style.maxHeightFraction ?: defaults.maxHeightFraction
                edgeMargin = style.edgeMargin ?: defaults.edgeMargin
            }
            is StyledDialog.Style.ToolbarDialog -> {
                shape = style.shape ?: defaults.shape
                maxWidth = style.maxWidth ?: defaults.toolbarMaxWidth
                maxHeightFraction = style.maxHeightFraction ?: defaults.maxHeightFraction
                edgeMargin = style.edgeMargin ?: defaults.edgeMargin
            }
            is StyledDialog.Style.BottomSheet -> {
                shape = style.shape ?: defaults.sheetShape
                maxWidth = style.maxWidth ?: defaults.sheetMaxWidth
                maxHeightFraction = style.maxHeightFraction ?: defaults.maxHeightFraction
                edgeMargin = style.edgeMargin ?: defaults.edgeMargin
            }
            is StyledDialog.Style.Fullscreen -> {
                shape = RectangleShape
                maxWidth = Dp.Infinity
                maxHeightFraction = 1f
                edgeMargin = 0.dp
            }
            is StyledDialog.Style.FloatingWindow -> error("FloatingWindow handled above")
        }
        requireModalBounds(maxWidth, maxHeightFraction, edgeMargin)
        if (style is StyledDialog.Style.Dialog) {
            Modal(
                onDismissRequest, modifier, shape, maxWidth, maxHeightFraction, edgeMargin,
                neutralActionPlacement, properties, title, buttons, content,
            )
        } else {
            Dialog(
                onDismissRequest = onDismissRequest,
                properties = if (
                    style is StyledDialog.Style.BottomSheet ||
                    style is StyledDialog.Style.Fullscreen ||
                    canExpandToolbar
                ) {
                    edgeToEdgeDialogProperties(
                        dismissOnBackPress = properties.dismissOnBackPress,
                        transparentScrim = style is StyledDialog.Style.Fullscreen,
                    )
                } else DialogProperties(
                    dismissOnBackPress = properties.dismissOnBackPress,
                    dismissOnClickOutside = false,
                    usePlatformDefaultWidth = false,
                ),
            ) {
                DialogScrimEffect(
                    dimAmount = if (style is StyledDialog.Style.Fullscreen) 0f else modalScrimAlpha,
                )
                if (style is StyledDialog.Style.BottomSheet) {
                    FoundationDialogSheet(
                        onDismissRequest, onDismissRequestWithoutAnimation,
                        modifier, shape, properties, style.options,
                        containerColor, title, buttons, visible, isVisible, content, modal = true,
                        verticalActions = verticalAlertActions,
                        fullscreenActionsInToolbar = fullscreenActionsInToolbar,
                        centeredTitle = centeredTitle,
                        presentationMapping = presentationMapping,
                        positiveActionFirst = positiveActionFirst,
                        actionSpacing = actionSpacing,
                        actionRowSpacing = actionRowSpacing,
                        stackPositiveActionFirst = stackPositiveActionFirst,
                        neutralActionPlacement = neutralActionPlacement,
                        footerTopPadding = sheetFooterTopPadding,
                        maxWidth = maxWidth,
                        maxHeightFraction = maxHeightFraction,
                        edgeMargin = edgeMargin,
                    )
                } else {
                    FoundationDialogBounds(
                        maxWidth, maxHeightFraction, edgeMargin, properties, onDismissRequest,
                        fullscreen = style is StyledDialog.Style.Fullscreen,
                        fullscreenProgress = if (canExpandToolbar) {
                            toolbarExpansionProgress.floatValue
                        } else {
                            null
                        },
                        onFullscreenTravelChanged = if (canExpandToolbar) {
                            { toolbarDragTravelPx.floatValue = it }
                        } else {
                            null
                        },
                    ) { bounds ->
                        if (style is StyledDialog.Style.Fullscreen) {
                            val fullscreenVisibility = remember { MutableTransitionState(false) }
                            LaunchedEffect(visible) { fullscreenVisibility.targetState = visible }
                            AnimatedVisibility(
                                visibleState = fullscreenVisibility,
                                modifier = bounds.then(modifier)
                                    .dialogInput(properties.dismissOnBackPress, onDismissRequest),
                                enter = if (LocalStyledDialogEnterAnimationEnabled.current) {
                                    fullscreenEnterTransition(style.animation)
                                } else {
                                    EnterTransition.None
                                },
                                exit = fullscreenExitTransition(style.animation),
                            ) {
                                val transitionProgress by transition.animateFloat(
                                    transitionSpec = {
                                        if (
                                            initialState == EnterExitState.PreEnter &&
                                            targetState == EnterExitState.Visible &&
                                            !LocalStyledDialogEnterAnimationEnabled.current
                                        ) {
                                            snap()
                                        } else {
                                            tween(DIALOG_VISIBILITY_ANIMATION_DURATION_MILLIS)
                                        }
                                    },
                                    label = "fullscreenDialogVisibility",
                                ) { state ->
                                    if (state == EnterExitState.Visible) 1f else 0f
                                }
                                val windowHeight = LocalWindowInfo.current.containerSize.height
                                    .coerceAtLeast(1)
                                val density = LocalDensity.current
                                val barInsets = WindowInsets.safeDrawing.exclude(WindowInsets.ime)
                                val statusBarInset =
                                    barInsets.getTop(density).coerceIn(0, windowHeight)
                                val navigationBarInset =
                                    barInsets.getBottom(density).coerceIn(0, windowHeight)
                                val statusBarThreshold: Float
                                val navigationBarThreshold: Float
                                when (val animation = style.animation) {
                                    StyledDialog.FullscreenAnimation.Fade -> {
                                        statusBarThreshold = 1f
                                        navigationBarThreshold = 1f
                                    }
                                    is StyledDialog.FullscreenAnimation.Slide -> when (animation.direction) {
                                        StyledDialog.FullscreenAnimation.SlideDirection.FromTop -> {
                                            statusBarThreshold = 0f
                                            navigationBarThreshold =
                                                (windowHeight - navigationBarInset).toFloat() /
                                                    windowHeight
                                        }
                                        StyledDialog.FullscreenAnimation.SlideDirection.FromBottom -> {
                                            statusBarThreshold =
                                                (windowHeight - statusBarInset).toFloat() /
                                                    windowHeight
                                            navigationBarThreshold =
                                                navigationBarInset.toFloat() / windowHeight
                                        }
                                        StyledDialog.FullscreenAnimation.SlideDirection.FromLeft,
                                        StyledDialog.FullscreenAnimation.SlideDirection.FromRight -> {
                                            statusBarThreshold = 1f
                                            navigationBarThreshold = 1f
                                        }
                                    }
                                }
                                val applyStatusBarStyle =
                                    transitionProgress > 0f &&
                                        transitionProgress >= statusBarThreshold
                                val applyNavigationBarStyle =
                                    transitionProgress > 0f &&
                                        transitionProgress >= navigationBarThreshold
                                Fullscreen(
                                    Modifier.fillMaxSize(), shape, title, buttons, content,
                                    edgeToEdge = true,
                                    expandableHeader = style.expandableHeader,
                                    neutralActionPlacement = neutralActionPlacement,
                                    applyStatusBarStyle = applyStatusBarStyle,
                                    applyNavigationBarStyle = applyNavigationBarStyle,
                                )
                            }
                        } else {
                            Fullscreen(
                                bounds.then(modifier).dialogInput(
                                    properties.dismissOnBackPress,
                                    onDismissRequest,
                                ),
                                shape, title, buttons, content,
                                edgeToEdge = toolbarExpansionProgress.floatValue >= 0.999f,
                                neutralActionPlacement = neutralActionPlacement,
                                toolbarDragEnabled = canExpandToolbar &&
                                    (canExitToolbarFullscreen || !toolbarExpanded.value),
                                toolbarExpansionProgress = toolbarExpansionProgress.floatValue,
                                onToolbarDragStarted = { toolbarDragging.value = true },
                                onToolbarDragDelta = { delta ->
                                    if (delta <= 0f || canExitToolbarFullscreen || !toolbarExpanded.value) {
                                        val travel = toolbarDragTravelPx.floatValue.coerceAtLeast(1f)
                                        toolbarExpansionProgress.floatValue =
                                            (toolbarExpansionProgress.floatValue - delta / travel).coerceIn(0f, 1f)
                                    }
                                },
                                onToolbarDragStopped = { velocity ->
                                    if (!toolbarExpanded.value || canExitToolbarFullscreen) {
                                        val travel = toolbarDragTravelPx.floatValue.coerceAtLeast(1f)
                                        val projectedProgress =
                                            toolbarExpansionProgress.floatValue - velocity * 0.15f / travel
                                        toolbarExpanded.value = projectedProgress >= 0.5f
                                    }
                                    toolbarDragging.value = false
                                },
                                onToggleExpanded = {
                                    if (!toolbarExpanded.value || canExitToolbarFullscreen) {
                                        toggleToolbarExpansion()
                                    }
                                },
                                toolbarCanExit = canExitToolbarFullscreen,
                            )
                        }
                    }

                }
            }
        }
    }

    @Composable
    protected open fun Modal(
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        shape: Shape,
        maxWidth: Dp,
        maxHeightFraction: Float,
        edgeMargin: Dp,
        neutralActionPlacement: StyledDialog.NeutralActionPlacement,
        properties: StyledDialog.Properties,
        title: (@Composable () -> Unit)?,
        buttons: StyledDialog.Buttons,
        content: @Composable ColumnScope.(PaddingValues) -> Unit,
    ) {
        Dialog(
            onDismissRequest,
            properties = DialogProperties(
                dismissOnBackPress = properties.dismissOnBackPress,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
            ),
        ) {
            DialogScrimEffect(dimAmount = modalScrimAlpha)
            FoundationDialogBounds(
                maxWidth, maxHeightFraction, edgeMargin, properties, onDismissRequest,
            ) { bounds ->
                Alert(
                    bounds.then(modifier).dialogInput(properties.dismissOnBackPress, onDismissRequest),
                    shape, title, buttons, neutralActionPlacement, content,
                )
            }
        }
    }

    @Composable
    protected open fun Alert(
        modifier: Modifier,
        shape: Shape,
        title: (@Composable () -> Unit)?,
        buttons: StyledDialog.Buttons,
        neutralActionPlacement: StyledDialog.NeutralActionPlacement,
        content: @Composable ColumnScope.(PaddingValues) -> Unit,
    ) {
        StyledSurface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            shadowElevation = 8.dp,
        ) {
            Column {
                if (title != null) {
                    Box(
                        Modifier.fillMaxWidth().padding(
                            start = alertPadding,
                            top = alertPadding,
                            end = alertPadding,
                            bottom = alertTitleSpacing,
                        ),
                        contentAlignment = if (centeredTitle) Alignment.Center else Alignment.CenterStart,
                    ) {
                        UpdateStyledThemeLocals(
                            textStyle = alertTitleStyle.copy(
                                textAlign = if (centeredTitle) TextAlign.Center else TextAlign.Start,
                            ),
                        ) {
                            title()
                        }
                    }
                }
                Column(
                    Modifier.weight(1f, fill = false).fillMaxWidth()
                        .padding(bottom = if (buttons.isEmpty) 0.dp else alertActionSpacing),
                ) {
                    content(
                        PaddingValues(
                            start = alertPadding,
                            top = if (title == null) alertPadding else 0.dp,
                            end = alertPadding,
                            bottom = if (buttons.isEmpty) alertPadding else 0.dp,
                        ),
                    )
                }
                DialogActions(
                    buttons, StyledDialog.Context.DialogAction,
                    neutralActionPlacement = neutralActionPlacement,
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = alertPadding)
                        .padding(bottom = alertPadding),
                    vertical = verticalAlertActions,
                    positiveFirst = positiveActionFirst,
                    itemSpacing = actionSpacing,
                    rowSpacing = actionRowSpacing,
                    stackPositiveFirst = stackPositiveActionFirst,
                )
            }
        }
    }

    @Composable
    private fun Fullscreen(
        modifier: Modifier,
        shape: Shape,
        title: (@Composable () -> Unit)?,
        buttons: StyledDialog.Buttons,
        content: @Composable ColumnScope.(PaddingValues) -> Unit,
        edgeToEdge: Boolean,
        neutralActionPlacement: StyledDialog.NeutralActionPlacement,
        toolbarDragEnabled: Boolean = false,
        toolbarExpansionProgress: Float = 0f,
        onToolbarDragStarted: () -> Unit = {},
        onToolbarDragDelta: (Float) -> Unit = {},
        onToolbarDragStopped: (Float) -> Unit = {},
        onToggleExpanded: () -> Unit = {},
        toolbarCanExit: Boolean = true,
        expandableHeader: StyledDialog.Style.Fullscreen.ExpandableHeader? = null,
        applyStatusBarStyle: Boolean = true,
        applyNavigationBarStyle: Boolean = true,
    ) {
        val expandableHeaderEnabled = expandableHeader != null && title != null
        val safeInsetProgress = if (toolbarDragEnabled) {
            toolbarExpansionProgress.coerceIn(0f, 1f)
        } else if (edgeToEdge) {
            1f
        } else {
            0f
        }
        val safeInsets = WindowInsets.safeDrawing.exclude(WindowInsets.ime)
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val scaledSafeInsets = WindowInsets(
            (safeInsets.getLeft(density, layoutDirection) * safeInsetProgress).roundToInt(),
            (safeInsets.getTop(density) * safeInsetProgress).roundToInt(),
            (safeInsets.getRight(density, layoutDirection) * safeInsetProgress).roundToInt(),
            (safeInsets.getBottom(density) * safeInsetProgress).roundToInt(),
        )
        val toolbarInsets = scaledSafeInsets.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        )
        val expandableHeaderBehavior = rememberStyledExpandableTopBarScrollBehavior()
        val headerContainerColor = expandableHeader?.containerColor ?: fullscreenContainerColor
        val headerContentColor = expandableHeader?.contentColor
            ?: StyledTheme.contentColorFor(headerContainerColor)
        val expandedHeaderContainerColor =
            expandableHeader?.expandedContainerColor ?: headerContainerColor
        val expandedHeaderContentColor = expandableHeader?.expandedContentColor
            ?: if (expandableHeader?.expandedContainerColor == null) {
                headerContentColor
            } else {
                StyledTheme.contentColorFor(expandedHeaderContainerColor)
            }
        val statusBarContainerColor = if (expandableHeaderEnabled) {
            expandedHeaderContainerColor
        } else {
            StyledTheme.colorScheme.surface
        }
        val footerButtons = if (fullscreenActionsInToolbar) {
            StyledDialog.Buttons(neutral = buttons.neutral)
        } else buttons
        val toolbarModifier = if (toolbarDragEnabled) {
            Modifier.draggable(
                state = rememberDraggableState(onToolbarDragDelta),
                orientation = Orientation.Vertical,
                onDragStarted = { onToolbarDragStarted() },
                onDragStopped = { velocity -> onToolbarDragStopped(velocity) },
            ).semantics {
                customActions = if (toolbarExpansionProgress >= 0.5f && !toolbarCanExit) {
                    emptyList()
                } else {
                    listOf(
                        CustomAccessibilityAction(
                            if (toolbarExpansionProgress >= 0.5f) {
                                "Restore bounded dialog"
                            } else {
                                "Expand fullscreen dialog"
                            },
                        ) {
                            onToggleExpanded()
                            true
                        },
                    )
                }
            }
        } else {
            Modifier
        }
        if (edgeToEdge) {
            SystemBarStyleEffect(
                statusBar = if (applyStatusBarStyle) {
                    systemBarIconStyleFor(statusBarContainerColor, StyledTheme.colorScheme.background)
                } else null,
                navigationBar = if (applyNavigationBarStyle) {
                    systemBarIconStyleFor(fullscreenContainerColor, StyledTheme.colorScheme.background)
                } else null,
            )
        }
        StyledSurface(
            modifier = modifier,
            shape = if (toolbarExpansionProgress >= 0.999f) RectangleShape else shape,
            color = fullscreenContainerColor,
        ) {
            Column(
                Modifier.fillMaxSize().then(
                    if (expandableHeaderEnabled) {
                        Modifier.nestedScroll(expandableHeaderBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
            ) {
                val navigation: @Composable () -> Unit = {
                    if (fullscreenActionsInToolbar) {
                        DialogButton(
                            buttons.negative, StyledDialog.ActionSlot.Negative,
                            StyledDialog.Context.FullscreenAction,
                            autoPresentation = presentationMapping(StyledDialog.ActionSlot.Negative),
                        )
                    }
                }
                val actions: @Composable RowScope.() -> Unit = {
                    if (fullscreenActionsInToolbar) {
                        DialogButton(
                            buttons.positive, StyledDialog.ActionSlot.Positive,
                            StyledDialog.Context.FullscreenAction,
                            autoPresentation = presentationMapping(StyledDialog.ActionSlot.Positive),
                        )
                    }
                }
                if (expandableHeaderEnabled) {
                    StyledExpandableTopBar(
                        behavior = expandableHeaderBehavior,
                        expandedHeight = expandableHeader?.expandedHeight,
                        containerColor = headerContainerColor,
                        contentColor = headerContentColor,
                        expandedContainerColor = expandedHeaderContainerColor,
                        expandedContentColor = expandedHeaderContentColor,
                        modifier = toolbarModifier,
                        windowInsets = toolbarInsets,
                        navigationIcon = navigation,
                        actions = actions,
                        title = { title?.invoke() },
                    )
                } else if (centeredTitle) {
                    StyledCenterAlignedTopBar(
                        modifier = toolbarModifier,
                        windowInsets = toolbarInsets,
                        navigationIcon = navigation,
                        actions = actions,
                        title = { title?.invoke() },
                    )
                } else {
                    StyledTopBar(
                        modifier = toolbarModifier,
                        windowInsets = toolbarInsets,
                        navigationIcon = navigation,
                        actions = actions,
                        title = { title?.invoke() },
                    )
                }
                val safePadding = scaledSafeInsets.only(
                    WindowInsetsSides.Horizontal,
                ).asPaddingValues()
                val safeBottomPadding = if (footerButtons.isEmpty) {
                    scaledSafeInsets.only(WindowInsetsSides.Bottom)
                        .asPaddingValues().calculateBottomPadding()
                } else 0.dp
                val contentWindowInsets = if (footerButtons.isEmpty) {
                    scaledSafeInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                } else {
                    scaledSafeInsets.only(WindowInsetsSides.Horizontal)
                }
                val largePadding = StyledTheme.spacing.large
                Column(
                    Modifier.weight(1f).fillMaxWidth()
                        .consumeWindowInsets(contentWindowInsets),
                ) {
                    content(
                        PaddingValues(
                            start = largePadding + safePadding.calculateStartPadding(layoutDirection),
                            top = largePadding,
                            end = largePadding + safePadding.calculateEndPadding(layoutDirection),
                            bottom = largePadding + safeBottomPadding,
                        ),
                    )
                }
                if (!footerButtons.isEmpty) {
                    DialogActions(
                        footerButtons, StyledDialog.Context.FullscreenAction,
                        neutralActionPlacement = neutralActionPlacement,
                        Modifier.windowInsetsPadding(
                            scaledSafeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                        ).padding(
                            start = StyledTheme.spacing.large,
                            end = StyledTheme.spacing.large,
                            bottom = StyledTheme.spacing.large,
                        ),
                        positiveFirst = positiveActionFirst,
                        itemSpacing = actionSpacing,
                        rowSpacing = actionRowSpacing,
                        stackPositiveFirst = stackPositiveActionFirst,
                    )
                }
            }
        }
    }

    private fun fullscreenEnterTransition(
        animation: StyledDialog.FullscreenAnimation,
    ): EnterTransition {
        val duration = DIALOG_VISIBILITY_ANIMATION_DURATION_MILLIS
        return when (animation) {
            StyledDialog.FullscreenAnimation.Fade -> fadeIn(tween(durationMillis = duration))
            is StyledDialog.FullscreenAnimation.Slide -> when (animation.direction) {
                StyledDialog.FullscreenAnimation.SlideDirection.FromLeft ->
                    slideInHorizontally(animationSpec = tween(durationMillis = duration)) { -it }
                StyledDialog.FullscreenAnimation.SlideDirection.FromRight ->
                    slideInHorizontally(animationSpec = tween(durationMillis = duration)) { it }
                StyledDialog.FullscreenAnimation.SlideDirection.FromTop ->
                    slideInVertically(animationSpec = tween(durationMillis = duration)) { -it }
                StyledDialog.FullscreenAnimation.SlideDirection.FromBottom ->
                    slideInVertically(animationSpec = tween(durationMillis = duration)) { it }
            }
        }
    }

    private fun fullscreenExitTransition(
        animation: StyledDialog.FullscreenAnimation,
    ): ExitTransition {
        val duration = DIALOG_VISIBILITY_ANIMATION_DURATION_MILLIS
        return when (animation) {
            StyledDialog.FullscreenAnimation.Fade -> fadeOut(tween(durationMillis = duration))
            is StyledDialog.FullscreenAnimation.Slide -> when (animation.direction) {
                StyledDialog.FullscreenAnimation.SlideDirection.FromLeft ->
                    slideOutHorizontally(animationSpec = tween(durationMillis = duration)) { -it }
                StyledDialog.FullscreenAnimation.SlideDirection.FromRight ->
                    slideOutHorizontally(animationSpec = tween(durationMillis = duration)) { it }
                StyledDialog.FullscreenAnimation.SlideDirection.FromTop ->
                    slideOutVertically(animationSpec = tween(durationMillis = duration)) { -it }
                StyledDialog.FullscreenAnimation.SlideDirection.FromBottom ->
                    slideOutVertically(animationSpec = tween(durationMillis = duration)) { it }
            }
        }
    }
}
