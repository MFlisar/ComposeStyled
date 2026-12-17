package com.michaelflisar.composestyled.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.michaelflisar.composestyled.registry.LocalStyledRegistry
import com.michaelflisar.composestyled.registry.StyledComponent
import com.michaelflisar.composestyled.registry.StyledComponentWithDefaults
import com.michaelflisar.composestyled.registry.StyledKey

object StyledClickable {

    // -------------
    // 1) key
    // -------------

    val Key = StyledKey<Implementation>("StyledClickable")
    val DefaultsKey = StyledKey<Defaults>("StyledClickableDefaults")

    // -------------
    // 2) defaults
    // -------------

    @Stable
    data class Defaults(
        val shape: Shape,
        val contentPadding: PaddingValues,
        val minHeight: Dp,
    )

    // -------------
    // 5) implementation
    // -------------

    interface Implementation : StyledComponent<Implementation>, StyledComponentWithDefaults<Defaults> {
        override val key: StyledKey<Implementation>
            get() = Key

        override val defaultsKey: StyledKey<Defaults>
            get() = DefaultsKey

        @Composable
        fun Render(
            onClick: () -> Unit,
            onLongClick: (() -> Unit)?,
            modifier: Modifier,
            enabled: Boolean,
            interactionSource: MutableInteractionSource?,
            shape: Shape,
            contentPadding: PaddingValues,
            minHeight: Dp,
            content: @Composable RowScope.() -> Unit,
        )
    }
}

// -------------------------
// defaults
// -------------------------

object StyledClickableDefaults {

    val shape: Shape
        @Composable get() = LocalStyledRegistry.current[StyledClickable.DefaultsKey].shape

    val contentPadding: PaddingValues
        @Composable get() = LocalStyledRegistry.current[StyledClickable.DefaultsKey].contentPadding

    val minHeight: Dp
        @Composable get() = LocalStyledRegistry.current[StyledClickable.DefaultsKey].minHeight
}

// -------------------------
// public API
// -------------------------

/** A theme-rendered row with click and optional long-click handling, without a button's minimum width. */
@Composable
fun StyledClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    // defaults / customisation
    shape: Shape = StyledClickableDefaults.shape,
    contentPadding: PaddingValues = StyledClickableDefaults.contentPadding,
    minHeight: Dp = StyledClickableDefaults.minHeight,
    // content
    content: @Composable RowScope.() -> Unit,
) {
    LocalStyledRegistry.current[StyledClickable.Key].Render(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.withStyledInputPointerIcon(),
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        contentPadding = contentPadding,
        minHeight = minHeight,
        content = content,
    )
}
