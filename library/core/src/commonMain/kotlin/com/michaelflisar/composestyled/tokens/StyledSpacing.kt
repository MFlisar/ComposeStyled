package com.michaelflisar.composestyled.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.michaelflisar.composestyled.classes.StyledLocalMissingException

/** Semantic spacing scale used by Styled components and layouts. */
@Immutable
data class StyledSpacing(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
)

/** The spacing scale currently provided by the active Styled theme. */
val LocalStyledSpacing =
    staticCompositionLocalOf<StyledSpacing> { throw StyledLocalMissingException("LocalStyledSpacing") }
