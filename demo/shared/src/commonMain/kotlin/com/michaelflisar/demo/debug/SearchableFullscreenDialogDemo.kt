package com.michaelflisar.demo.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledInput
import com.michaelflisar.composestyled.ui.components.StyledListItem
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledLazyColumn
import com.michaelflisar.composestyled.ui.layout.StyledScaffold
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.state.rememberDialogState
import com.michaelflisar.demo.helper.DemoTopBar

private val searchableExercises = listOf(
    "Running",
    "Trail running",
    "Cycling",
    "Mountain biking",
    "Swimming",
    "Rowing",
    "Strength training",
    "Yoga",
    "Hiking",
    "Tennis",
    "Basketball",
    "Cross-country skiing",
    "Test 1",
    "Test 2",
    "Test 3",
    "Test 4",
    "Test 5",
    "Test 6",
    "Test 7",
    "Test 8",
    "Test 9",
    "Test 10",
    "Test 11",
    "Test 12",
    "Test 13",
    "Test 14",
    "Test 15",
    "Test 16",
    "Test 17",
    "Test 18",
    "Test 19",
    "Test 20"
)

@Composable
internal fun SearchableFullscreenDialogDemo(
    onBack: () -> Unit,
) {
    val dialog = rememberDialogState()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedExercise by rememberSaveable { mutableStateOf<String?>(null) }

    StyledScaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            DemoTopBar(
                containerColor = StyledTheme.colorScheme.primary,
                title = "Search dialog debug",
                onBack = onBack,
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(StyledTheme.padding.content),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
        ) {
            StyledText("Selected exercise: ${selectedExercise ?: "None"}")
            StyledButton(
                onClick = {
                    searchQuery = ""
                    dialog.show()
                },
            ) {
                StyledText("Open searchable fullscreen dialog")
            }
        }
    }

    StyledDialog(
        state = dialog,
        style = StyledDialog.Style.Fullscreen(),
        title = { StyledText("Choose exercise") },
        buttons = StyledDialog.Buttons(
            negative = StyledDialog.Button(label = "Close"),
        ),
    ) { contentPadding ->
        val filteredExercises = searchableExercises.filter {
            it.contains(searchQuery.trim(), ignoreCase = true)
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
        ) {
            StyledInput(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { StyledText("Search exercises") },
                placeholder = { StyledText("e.g. cycling") },
            )
            if (filteredExercises.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    StyledText("No exercises found")
                }
            } else {
                StyledLazyColumn(
                    itemSpacing = StyledTheme.spacing.small,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                    items(filteredExercises, key = { it }) { exercise ->
                        StyledListItem(
                            headline = { StyledText(exercise) },
                            onClick = {
                                selectedExercise = exercise
                                dialog.dismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}
