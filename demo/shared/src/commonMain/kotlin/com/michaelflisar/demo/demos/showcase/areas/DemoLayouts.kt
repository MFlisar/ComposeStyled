package com.michaelflisar.demo.demos.showcase.areas

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledPopupDropdownIndex
import com.michaelflisar.composestyled.ui.components.StyledSwitch
import com.michaelflisar.composestyled.ui.layout.StyledCollapsibleHeader
import com.michaelflisar.composestyled.ui.layout.StyledCollapsibleHeaderScrollBehavior
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledGrid
import com.michaelflisar.composestyled.ui.layout.StyledHorizontalScrollContainer
import com.michaelflisar.composestyled.ui.layout.StyledLazyColumn
import com.michaelflisar.composestyled.ui.layout.StyledLazyHorizontalGrid
import com.michaelflisar.composestyled.ui.layout.StyledLazyRow
import com.michaelflisar.composestyled.ui.layout.StyledLazyVerticalGrid
import com.michaelflisar.composestyled.ui.layout.StyledPager
import com.michaelflisar.composestyled.ui.layout.StyledPagerDefaults
import com.michaelflisar.composestyled.ui.layout.StyledSplitPanel
import com.michaelflisar.composestyled.ui.layout.StyledVerticalScrollContainer
import com.michaelflisar.composestyled.ui.layout.rememberStyledCollapsibleHeaderState
import com.michaelflisar.composestyled.ui.layout.rememberStyledSplitPanelState
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.state.rememberDialogState
import com.michaelflisar.composestyled.utils.ExpandState
import com.michaelflisar.demo.helper.RegionContainer
import com.michaelflisar.demo.helper.SubTitle
import kotlinx.coroutines.launch

@Composable
internal fun DemoLayouts(baseId: Int, expandState: ExpandState) {
    val items = listOf(
        "One", "Two", "Three", "Four", "Five", "Six",
        "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve",
    )

    RegionContainer(
        title = "Rows, columns, flow rows and static grid",
        id = baseId + 1,
        expanded = expandState,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium)) {
            StyledText("Row item one")
            StyledText("Row item two")
            StyledText("Row item three")
        }
        Column(verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium)) {
            StyledText("Column item one")
            StyledText("Column item two")
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
            maxItemsInEachRow = 2,
        ) {
            items.forEach { item ->
                StyledText(item)
            }
        }
        StyledGrid(
            columns = 3,
            rows = 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            spacing = StyledTheme.spacing.medium,
            contentPadding = PaddingValues(StyledTheme.spacing.small),
        ) { row, column ->
            StyledText("Cell $row, $column")
        }
    }

    RegionContainer(
        title = "Vertical scrollbar",
        id = baseId + 2,
        expanded = expandState,
    ) {
        StyledVerticalScrollContainer(
            modifier = Modifier.fillMaxWidth().height(120.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium)) {
                (1..8).forEach { index ->
                    StyledText("Scrollable item $index")
                }
            }
        }
    }

    RegionContainer(
        title = "Horizontal scrollbar",
        id = baseId + 3,
        expanded = expandState,
    ) {
        StyledHorizontalScrollContainer(
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
                modifier = Modifier.fillMaxHeight(),
            ) {
                (1..8).forEach { index ->
                    StyledText(
                        modifier = Modifier.width(96.dp),
                        text = "Item $index",
                    )
                }
            }
        }
    }

    RegionContainer(
        title = "Lazy layouts",
        id = baseId + 4,
        expanded = expandState,
    ) {
        SubTitle("Lazy column")
        StyledLazyColumn(
            itemSpacing = StyledTheme.spacing.medium,
            modifier = Modifier.fillMaxWidth().height(120.dp),
        ) {
            items(items) { item ->
                StyledText(item)
            }
        }

        SubTitle("Lazy row")
        StyledLazyRow(
            itemSpacing = StyledTheme.spacing.medium,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            items(items) { item ->
                StyledText(item)
            }
        }

        SubTitle("Lazy vertical grid")
        StyledLazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalItemSpacing = StyledTheme.spacing.medium,
            horizontalItemSpacing = StyledTheme.spacing.medium,
            modifier = Modifier.fillMaxWidth().height(120.dp),
        ) {
            items(items) { item ->
                StyledText(item)
            }
        }

        SubTitle("Lazy horizontal grid")
        StyledLazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            verticalItemSpacing = StyledTheme.spacing.medium,
            horizontalItemSpacing = StyledTheme.spacing.medium,
            modifier = Modifier.fillMaxWidth().height(120.dp),
        ) {
            items(items) { item ->
                StyledText(item)
            }
        }
    }

    RegionContainer(
        title = "Styled pager",
        id = baseId + 5,
        expanded = expandState,
    ) {
        val pages = listOf("Overview", "Details", "Settings")
        val pagerState = rememberPagerState { pages.size }
        StyledPager(
            modifier = Modifier.fillMaxWidth().height(220.dp),
            pages = pages,
            pagerState = pagerState,
            tab = { _, page -> StyledPagerDefaults.Tab(page) },
            pageContent = { _, page ->
                StyledText(
                    modifier = Modifier.padding(StyledTheme.padding.content),
                    text = "Content for $page",
                )
            },
        )
        StyledText("Selected page: ${pages[pagerState.currentPage]}")
    }

    RegionContainer(
        title = "Resizable split panels",
        id = baseId + 6,
        expanded = expandState,
    ) {
        val horizontalSplitState = rememberStyledSplitPanelState(180.dp)
        StyledSplitPanel(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            state = horizontalSplitState,
            firstPaneMinSize = 100.dp,
            firstPaneMaxSize = 280.dp,
            secondPaneMinSize = 100.dp,
            firstPaneContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StyledTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    StyledText("First pane")
                }
            },
            secondPaneContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StyledTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    StyledText("Second pane")
                }
            },
        )

        val verticalSplitState = rememberStyledSplitPanelState(64.dp)
        StyledSplitPanel(
            modifier = Modifier.fillMaxWidth().height(240.dp),
            orientation = Orientation.Vertical,
            state = verticalSplitState,
            firstPaneMinSize = 48.dp,
            firstPaneMaxSize = 180.dp,
            secondPaneMinSize = 48.dp,
            firstPaneContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StyledTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    StyledText("Top pane")
                }
            },
            secondPaneContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StyledTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    StyledText("Bottom pane")
                }
            },
        )
    }

    RegionContainer(
        title = "Collapsible header",
        id = baseId + 7,
        expanded = expandState,
    ) {
        val dialogState = rememberDialogState()
        val headerState = rememberStyledCollapsibleHeaderState()
        val snapToNearest = rememberSaveable { mutableStateOf(false) }
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()
        val scrollModes = listOf(
            "Enter always" to StyledCollapsibleHeaderScrollBehavior.EnterAlways,
            "Exit until collapsed" to StyledCollapsibleHeaderScrollBehavior.ExitUntilCollapsed,
        )
        val selectedScrollMode = rememberSaveable { mutableStateOf(1) }
        val scrollBehavior = scrollModes[selectedScrollMode.value].second
        val contentModes = listOf("Scrollable list", "Static content")
        val selectedContentMode = rememberSaveable { mutableStateOf(0) }

        StyledText(
            "Open the isolated scroll demo. The header collapses as its list scrolls; the sticky row stays visible.",
        )
        StyledButton(onClick = dialogState::show) {
            StyledText("Show collapsible header")
        }
        StyledDialog(
            state = dialogState,
            title = { StyledText("Collapsible header") },
            buttons = StyledDialog.Buttons(
                positive = StyledDialog.Button(
                    label = "Close",
                    onClick = { }
                )
            )
        ) { contentPadding ->
            Column(
                verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
                modifier = Modifier.padding(contentPadding),
            ) {
                StyledText(
                    "Scroll the list to collapse the header. Choose whether it expands immediately or only after the list reaches its start.",
                )
                StyledPopupDropdownIndex(
                    modifier = Modifier.fillMaxWidth(),
                    items = scrollModes.map { it.first },
                    selectedIndex = selectedScrollMode,
                    title = "Scroll behavior",
                )
                StyledPopupDropdownIndex(
                    modifier = Modifier.fillMaxWidth(),
                    items = contentModes,
                    selectedIndex = selectedContentMode,
                    title = "Content type",
                )
                StyledSwitch(
                    checked = snapToNearest.value,
                    onCheckedChange = { snapToNearest.value = it },
                    label = { StyledText("Snap to nearest endpoint") },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium)) {
                    StyledButton(onClick = { scope.launch { headerState.expand() } }) {
                        StyledText("Expand")
                    }
                    StyledButton(onClick = { scope.launch { headerState.collapse() } }) {
                        StyledText("Collapse")
                    }
                    StyledText("Collapsed: ${(headerState.collapsedFraction * 100).toInt()}%")
                }
                StyledCollapsibleHeader(
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    state = headerState,
                    scrollBehavior = scrollBehavior,
                    snapToNearest = snapToNearest.value,
                    header = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .background(StyledTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            StyledText("Collapsible header")
                        }
                    },
                    stickyHeader = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(StyledTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            StyledText("Sticky header")
                        }
                    },
                    content = {
                        if (selectedContentMode.value == 0) {
                            StyledLazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                state = listState,
                                itemSpacing = StyledTheme.spacing.small,
                            ) {
                                items((1..100).toList()) { index ->
                                    StyledText("Scrollable content $index")
                                }
                            }
                        } else {
                            StyledText("Static small content")
                        }
                    },
                )
            }
        }
    }

}
