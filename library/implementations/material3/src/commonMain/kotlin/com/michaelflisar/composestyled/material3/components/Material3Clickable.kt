package com.michaelflisar.composestyled.material3.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.ui.components.StyledClickable

class Material3Clickable internal constructor() : StyledClickable.Implementation {

    override val defaults: StyledClickable.Defaults
        @Composable get() = StyledClickable.Defaults(
            shape = RoundedCornerShape(percent = 50),
            contentPadding = ButtonDefaults.TextButtonContentPadding,
            minHeight = ButtonDefaults.MinHeight,
        )

    companion object {

        // -------------
        // 1) create
        // -------------

        @Composable
        fun create() = remember {
            Material3Clickable()
        }
    }

    @Composable
    override fun Render(
        onClick: () -> Unit,
        onLongClick: (() -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
        interactionSource: MutableInteractionSource?,
        shape: Shape,
        contentPadding: PaddingValues,
        minHeight: Dp,
        content: @Composable RowScope.() -> Unit,
    ) {
        val interactionModifier = Modifier.combinedClickable(
            interactionSource = interactionSource,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
            onLongClick = onLongClick,
        )

        Row(
            modifier = modifier
                .heightIn(min = maxOf(minHeight, StyledTheme.sizes.minimumInteractiveSize))
                .clip(shape)
                .then(interactionModifier)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
