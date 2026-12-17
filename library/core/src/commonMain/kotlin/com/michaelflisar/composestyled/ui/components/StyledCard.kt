package com.michaelflisar.composestyled.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.classes.ColorToken
import com.michaelflisar.composestyled.classes.CustomColors
import com.michaelflisar.composestyled.classes.asColorToken
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.registry.LocalStyledRegistry
import com.michaelflisar.composestyled.registry.StyledComponent
import com.michaelflisar.composestyled.registry.StyledComponentWithDefaults
import com.michaelflisar.composestyled.registry.StyledKey

object StyledCard {

    // -------------
    // 1) key
    // -------------

    val Key = StyledKey<Implementation>("StyledCard")
    val DefaultsKey = StyledKey<Defaults>("StyledCardDefaults")

    // -------------
    // 2) defaults
    // -------------

    @Stable
    data class Defaults(
        val shape: Shape,
        val contentPadding: PaddingValues,
    )

    // -------------
    // 3) roles / variants / context
    // -------------

    enum class Variant { Auto, Filled, Outlined }

    // -------------
    // 4) customization
    // -------------

    @Immutable
    class Customization internal constructor(
        val colors: CustomColors?,
        val border: ColorToken?,
        val borderThickness: Dp?,
        val elevation: Dp?,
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
            variant: Variant,
            modifier: Modifier,
            shape: Shape,
            customization: Customization?,
            onClick: (() -> Unit)?,
            onLongClick: (() -> Unit)?,
            enabled: Boolean,
            interactionSource: MutableInteractionSource?,
            content: @Composable ColumnScope.() -> Unit,
        )
    }
}

// -------------------------
// defaults
// -------------------------

object StyledCardDefaults {
    val shape: Shape
        @Composable get() = LocalStyledRegistry.current[StyledCard.DefaultsKey].shape

    val contentPadding: PaddingValues
        @Composable get() = LocalStyledRegistry.current[StyledCard.DefaultsKey].contentPadding

    fun customize(
        colors: CustomColors? = null,
        elevation: Dp? = null,
    ) = StyledCard.Customization(colors, null, null, elevation)

    fun customize(
        colors: CustomColors? = null,
        border: Color,
        elevation: Dp? = null,
        borderThickness: Dp = 1.dp,
    ) = customize(colors, border.asColorToken(), elevation, borderThickness)

    fun customize(
        colors: CustomColors? = null,
        border: ColorToken,
        elevation: Dp? = null,
        borderThickness: Dp = 1.dp,
    ) = StyledCard.Customization(colors, border, borderThickness, elevation)
}

// -------------------------
// public API
// -------------------------

/** Theme-rendered card with optional click and long-click handling and Styled content padding. */
@Composable
fun StyledCard(
    modifier: Modifier = Modifier,
    shape: Shape = StyledCardDefaults.shape,
    contentPadding: PaddingValues = StyledCardDefaults.contentPadding,
    customization: StyledCard.Customization? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    applyContentPadding: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    variant: StyledCard.Variant = StyledCard.Variant.Auto,
    content: @Composable ColumnScope.() -> Unit,
) {
    StyledCardImpl(
        variant = variant,
        modifier = modifier,
        shape = shape,
        contentPadding = contentPadding,
        customization = customization,
        onClick = onClick,
        onLongClick = onLongClick,
        enabled = enabled,
        applyContentPadding = applyContentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Outlined-style variant of [StyledCard]. */
@Composable
fun StyledOutlinedCard(
    modifier: Modifier = Modifier,
    shape: Shape = StyledCardDefaults.shape,
    contentPadding: PaddingValues = StyledCardDefaults.contentPadding,
    customization: StyledCard.Customization? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    applyContentPadding: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    StyledCardImpl(
        variant = StyledCard.Variant.Outlined,
        modifier = modifier,
        shape = shape,
        contentPadding = contentPadding,
        customization = customization,
        onClick = onClick,
        onLongClick = onLongClick,
        enabled = enabled,
        applyContentPadding = applyContentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

// -------------------------
// private API
// -------------------------

@Composable
private fun StyledCardImpl(
    variant: StyledCard.Variant,
    modifier: Modifier,
    shape: Shape,
    contentPadding: PaddingValues,
    customization: StyledCard.Customization?,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)?,
    enabled: Boolean,
    applyContentPadding: Boolean,
    interactionSource: MutableInteractionSource?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isInteractive = onClick != null || onLongClick != null
    val minimumHeightModifier = if (isInteractive) {
        Modifier.heightIn(min = StyledTheme.sizes.minimumInteractiveSize)
    } else {
        Modifier
    }
    val contentModifier = if (applyContentPadding) {
        minimumHeightModifier.padding(contentPadding)
    } else {
        minimumHeightModifier
    }

    LocalStyledRegistry.current[StyledCard.Key].Render(
        variant = variant,
        modifier = modifier,
        shape = shape,
        customization = customization,
        onClick = onClick,
        onLongClick = onLongClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = contentModifier,
            verticalArrangement = if (isInteractive) {
                Arrangement.Center
            } else {
                Arrangement.Top
            },
        ) {
            content()
        }
    }
}
