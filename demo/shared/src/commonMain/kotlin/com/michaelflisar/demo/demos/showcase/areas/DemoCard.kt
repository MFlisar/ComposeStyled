package com.michaelflisar.demo.demos.showcase.areas

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.classes.CustomColors
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.components.StyledCard
import com.michaelflisar.composestyled.ui.components.StyledCardDefaults
import com.michaelflisar.composestyled.ui.components.StyledOutlinedCard
import com.michaelflisar.composestyled.utils.ExpandState
import com.michaelflisar.demo.helper.RegionContainer
import com.michaelflisar.demo.helper.SubTitle

@Composable
internal fun DemoCard(baseId: Int, expandState: ExpandState) {
    RegionContainer(
        title = "Card",
        id = baseId + 1,
        expanded = expandState
    ) {
        SubTitle("Card Variants")
        StyledCard.Variant.entries.forEach { variant ->
            CardForVariant(
                variant,
                modifier = Modifier.fillMaxWidth()
            ) {
                StyledText("${variant.name} card")
            }
            val clicks = rememberSaveable { mutableStateOf(0) }
            CardForVariant(
                variant = variant,
                modifier = Modifier.fillMaxWidth(),
                onClick = { clicks.value++ },
            ) {
                StyledText("Clickable ${variant.name} card: ${clicks.value}")
            }
            CardForVariant(
                variant = variant,
                modifier = Modifier.fillMaxWidth(),
                onClick = {},
                enabled = false,
            ) {
                StyledText("Disabled ${variant.name} card")
            }
        }
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            onClick = {},
        ) {
            StyledText(
                "Clickable card minimum height",
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
        val longClicks = rememberSaveable { mutableStateOf(0) }
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            onLongClick = { longClicks.value++ },
        ) {
            StyledText("Long-click only: ${longClicks.value}")
        }
        val combinedClicks = rememberSaveable { mutableStateOf(0) }
        val combinedLongClicks = rememberSaveable { mutableStateOf(0) }
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { combinedClicks.value++ },
            onLongClick = { combinedLongClicks.value++ },
        ) {
            StyledText("Click: ${combinedClicks.value}; long-click: ${combinedLongClicks.value}")
        }
        SubTitle("Cards with Customization")
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 24.dp, top = 8.dp, end = 12.dp, bottom = 16.dp),
        ) {
            StyledText("Asymmetric content padding (start/end follow layout direction)")
        }
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            shape = StyledTheme.shapes.large,
            customization = StyledCardDefaults.customize(CustomColors.PrimarySurface),
            applyContentPadding = false,
        ) {
            StyledText("Custom padding", Modifier.padding(8.dp))
        }
        StyledCard(
            modifier = Modifier.fillMaxWidth(),
            customization = StyledCardDefaults.customize(elevation = 0.dp),
        ) {
            StyledText("Customized elevation without overriding colors")
        }
        StyledOutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            customization = StyledCardDefaults.customize(
                border = StyledTheme.colorScheme.primary,
                borderThickness = 2.dp,
            ),
        ) {
            StyledText("Customized border thickness")
        }

        StyledOutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            customization = StyledCardDefaults.customize(colors = CustomColors.PrimarySurface),
        ) {
            StyledText("Outlined card with customized background (Material 3)")
        }

        StyledOutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = {},
            enabled = false,
        ) {
            StyledText("Disabled clickable card")
        }
    }
}

@Composable
private fun CardForVariant(
    variant: StyledCard.Variant,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = StyledCardDefaults.shape,
    contentPadding: PaddingValues = StyledCardDefaults.contentPadding,
    customization: StyledCard.Customization? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    applyContentPadding: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    StyledCard(
        modifier = modifier,
        variant = variant,
        shape = shape,
        contentPadding = contentPadding,
        customization = customization,
        onClick = onClick,
        enabled = enabled,
        applyContentPadding = applyContentPadding,
        content = content,
    )
}
