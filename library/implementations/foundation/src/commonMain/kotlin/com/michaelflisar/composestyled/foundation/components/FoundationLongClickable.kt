package com.michaelflisar.composestyled.foundation.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import com.michaelflisar.composestyled.runtime.InternalComposeStyledApi

@InternalComposeStyledApi
@Composable
fun Modifier.foundationLongClickable(
    enabled: Boolean,
    interactionSource: MutableInteractionSource?,
    onLongClick: () -> Unit,
): Modifier {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val currentOnLongClick by rememberUpdatedState(onLongClick)

    val interactionModifier = if (enabled) {
        indication(source, LocalIndication.current)
            .pointerInput(source) {
                detectTapGestures(
                    onPress = { position ->
                        val press = PressInteraction.Press(position)
                        source.emit(press)
                        val released = tryAwaitRelease()
                        source.emit(
                            if (released) {
                                PressInteraction.Release(press)
                            } else {
                                PressInteraction.Cancel(press)
                            }
                        )
                    },
                    onLongPress = { currentOnLongClick() },
                )
            }
    } else {
        Modifier
    }

    return interactionModifier.semantics {
        if (enabled) {
            onLongClick(action = {
                currentOnLongClick()
                true
            })
        } else {
            disabled()
        }
    }
}
