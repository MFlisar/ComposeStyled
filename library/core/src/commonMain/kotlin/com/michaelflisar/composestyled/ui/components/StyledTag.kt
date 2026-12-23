package com.michaelflisar.composestyled.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.tokens.LocalStyledTextStyle

object StyledTagDefaults {
    val shape: Shape = CircleShape

    val containerColor: Color
        @Composable get() = StyledTheme.colorScheme.surfaceVariant

    val contentColor: Color
        @Composable get() = StyledTheme.colorScheme.onSurfaceVariant

    val contentPadding: PaddingValues
        @Composable get() = PaddingValues(
            horizontal = StyledTheme.spacing.small,
            vertical = 2.dp,
        )

    val textStyle: TextStyle
        @Composable get() = StyledTheme.typography.labelSmall
}

/**
 * Displays non-interactive, tag-like content with the active theme's colors and typography.
 */
@Composable
fun StyledTag(
    modifier: Modifier = Modifier,
    shape: Shape = StyledTagDefaults.shape,
    containerColor: Color = StyledTagDefaults.containerColor,
    contentColor: Color = StyledTagDefaults.contentColor,
    contentPadding: PaddingValues = StyledTagDefaults.contentPadding,
    textStyle: TextStyle = StyledTagDefaults.textStyle,
    content: @Composable RowScope.() -> Unit,
) {
    StyledSurface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        CompositionLocalProvider(LocalStyledTextStyle provides textStyle) {
            Row(
                modifier = Modifier.padding(contentPadding),
                horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
