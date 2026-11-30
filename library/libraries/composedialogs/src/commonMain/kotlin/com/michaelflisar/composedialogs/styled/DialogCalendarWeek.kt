package com.michaelflisar.composedialogs.styled

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.libraries.composedialogs.resources.Res
import com.michaelflisar.composestyled.libraries.composedialogs.resources.composedialogs_calendar_week_label
import com.michaelflisar.composestyled.libraries.composedialogs.resources.composedialogs_calendar_week_next_year
import com.michaelflisar.composestyled.libraries.composedialogs.resources.composedialogs_calendar_week_previous_year
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledButtonDefaults
import com.michaelflisar.composestyled.ui.components.StyledIconButton
import com.michaelflisar.composestyled.ui.components.StyledSurface
import com.michaelflisar.composestyled.ui.icons.StyledIcons
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledDialogDefaults
import com.michaelflisar.composestyled.ui.layout.StyledLazyColumn
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.state.DialogState
import com.michaelflisar.composestyled.utils.Validator
import com.michaelflisar.composestyled.utils.rememberValidator
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/**
 * Shows an ISO calendar-week picker in a Styled dialog.
 *
 * The pager moves between years, and each page lists that year's calendar weeks.
 * Tapping the year opens a year selector; selecting a year keeps the current
 * week number where possible. The selected week is scrolled into view when the
 * dialog opens, but later selections do not move the list.
 *
 * @param week the selected ISO calendar week state
 * @param config the supported year range and year/weekday label formatters
 * @param validator validates each selected calendar week
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DialogCalendarWeek(
    state: DialogState,
    week: MutableState<CalendarWeek>,
    config: CalendarWeekConfig = CalendarWeekDefaults.config(),
    validator: Validator<CalendarWeek> = rememberValidator(week.value),
    modifier: Modifier = Modifier,
    style: StyledDialog.Style = StyledDialogDefaults.style,
    properties: StyledDialog.Properties = StyledDialog.Properties(),
    title: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    buttons: StyledDialog.Buttons = StyledDialog.Buttons(),
    onDismissRequest: () -> Unit = state::dismiss,
) {
    LaunchedEffect(week.value, validator) {
        validator.update(week.value)
    }
    val validatedWeek = remember(week, validator) {
        object : MutableState<CalendarWeek> {
            override var value: CalendarWeek
                get() = week.value
                set(value) {
                    if (validator.check(value)) {
                        week.value = value
                    }
                }

            override operator fun component1(): CalendarWeek = value

            override operator fun component2(): (CalendarWeek) -> Unit = { value = it }
        }
    }
    val selectedWeek = week.value
    val initialSelectedWeek = remember(state.visible) {
        week.value
    }
    val years = remember(config.years) { config.years.toList() }
    val isSelectingYear = remember(state.visible) { mutableStateOf(false) }
    val initialWeekScrollPending = remember(state.visible) { mutableStateOf(state.visible) }
    val selectedWeekToScroll = remember(state.visible) { mutableStateOf<CalendarWeek?>(null) }
    val yearListState = rememberLazyListState()
    val pagerState = key(state.visible) {
        val initialPage = (initialSelectedWeek.year - config.years.first)
            .coerceIn(0, config.years.count() - 1)
        rememberPagerState(
            initialPage = initialPage,
            pageCount = { config.years.count() },
        )
    }
    val coroutineScope = rememberCoroutineScope()
    val currentWeek = remember {
        CalendarWeek.from(
            Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date,
        )
    }
    val weekLabel = stringResource(Res.string.composedialogs_calendar_week_label)
    val previousYearLabel = stringResource(Res.string.composedialogs_calendar_week_previous_year)
    val nextYearLabel = stringResource(Res.string.composedialogs_calendar_week_next_year)

    LaunchedEffect(isSelectingYear.value, selectedWeek, config.years) {
        if (isSelectingYear.value) {
            val selectedYearIndex = (selectedWeek.year - config.years.first)
                .coerceIn(0, years.lastIndex)
            yearListState.scrollToItem(selectedYearIndex)
        }
    }

    LaunchedEffect(week.value, config.years) {
        val page = (week.value.year - config.years.first)
            .coerceIn(0, config.years.count() - 1)
        if (page != pagerState.currentPage) {
            pagerState.scrollToPage(page)
        }
    }

    StyledDialog(
        state = state,
        modifier = modifier,
        style = style,
        properties = properties,
        title = StyledDialogDefaults.title(icon, title),
        buttons = buttons,
        onDismissRequest = onDismissRequest,
        content = StyledDialogDefaults.content {
            if (state.visible) {
                BackHandler(enabled = isSelectingYear.value) {
                    isSelectingYear.value = false
                }
                AnimatedContent(
                    targetState = isSelectingYear.value,
                    label = "calendar-week-year-selector",
                ) { selectingYear ->
                    if (selectingYear) {
                        StyledLazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp),
                            state = yearListState,
                            itemSpacing = StyledTheme.spacing.small,
                        ) {
                            items(
                                items = years,
                                key = { it },
                            ) { year ->
                                StyledButton(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        val selectedWeekInYear = bestWeekForYear(
                                            year = year,
                                            selectedWeekNumber = selectedWeek.weekNumber,
                                        )
                                        validatedWeek.value = selectedWeekInYear
                                        if (week.value == selectedWeekInYear) {
                                            selectedWeekToScroll.value = selectedWeekInYear
                                        }
                                        isSelectingYear.value = false
                                    },
                                    variant = if (year == selectedWeek.year) {
                                        StyledButton.Variant.Filled
                                    } else {
                                        StyledButton.Variant.Outlined
                                    },
                                ) {
                                    StyledText(config.formatterYearSelectorList(year))
                                }
                            }
                        }
                    } else {
                        val year = config.years.first + pagerState.currentPage
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(
                                    StyledTheme.spacing.small,
                                ),
                            ) {
                                StyledIconButton(
                                    modifier = Modifier
                                        .width(48.dp),
                                    enabled = pagerState.currentPage > 0,
                                    onClick = {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                        }
                                    },
                                    variant = StyledButton.Variant.Plain,
                                    icon = StyledIcons.SubmenuBack,
                                    contentDescription = previousYearLabel,
                                )
                                StyledButton(
                                    modifier = Modifier.weight(1f),
                                    onClick = { isSelectingYear.value = true },
                                    variant = StyledButton.Variant.Plain,
                                ) {
                                    StyledText(
                                        text = config.formatterSelectedYear(year),
                                        style = StyledTheme.typography.titleMedium,
                                    )
                                }
                                StyledIconButton(
                                    modifier = Modifier
                                        .width(48.dp),
                                    enabled = pagerState.currentPage < config.years.count() - 1,
                                    onClick = {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                        }
                                    },
                                    variant = StyledButton.Variant.Plain,
                                    icon = StyledIcons.Submenu,
                                    contentDescription = nextYearLabel,
                                )
                            }
                            StyledButton(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                onClick = {},
                                variant = StyledButton.Variant.Outlined,
                                customization = StyledButtonDefaults.customize(
                                    border = Color.Transparent,
                                    borderThickness = 0.dp,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StyledText(
                                        text = weekLabel,
                                        modifier = Modifier.width(36.dp),
                                        style = StyledTheme.typography.labelSmall,
                                        color = StyledTheme.colorScheme.onSurfaceVariant,
                                    )
                                    DayOfWeek.entries.forEach { day ->
                                        StyledText(
                                            text = config.formatterWeekDayLabel(day),
                                            modifier = Modifier.weight(1f),
                                            style = StyledTheme.typography.labelSmall,
                                            color = StyledTheme.colorScheme.onSurfaceVariant,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        )
                                    }
                                }
                            }
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 420.dp),
                            ) { page ->
                                val pageYear = config.years.first + page
                                val weeks = remember(pageYear) { weeksInIsoYear(pageYear) }
                                val listState = rememberLazyListState()
                                LaunchedEffect(
                                    state.visible,
                                    pageYear,
                                    selectedWeekToScroll.value,
                                    initialWeekScrollPending.value,
                                ) {
                                    if (!state.visible) return@LaunchedEffect
                                    val newlySelectedWeek = selectedWeekToScroll.value
                                    if (newlySelectedWeek?.year == pageYear) {
                                        listState.scrollToItem(newlySelectedWeek.weekNumber - 1)
                                        selectedWeekToScroll.value = null
                                        initialWeekScrollPending.value = false
                                    } else if (
                                        initialWeekScrollPending.value &&
                                        pageYear == initialSelectedWeek.year
                                    ) {
                                        listState.scrollToItem(
                                            initialSelectedWeek.weekNumber - 1,
                                        )
                                        initialWeekScrollPending.value = false
                                    }
                                }
                                StyledLazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    state = listState,
                                    itemSpacing = StyledTheme.spacing.small,
                                ) {
                                    items(
                                        items = weeks,
                                        key = { it.weekNumber },
                                    ) { week ->
                                        CalendarWeekItem(
                                            week = week,
                                            isSelected = week == selectedWeek,
                                            isCurrentWeek = week == currentWeek,
                                            onClick = { validatedWeek.value = week },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun CalendarWeekItem(
    week: CalendarWeek,
    isSelected: Boolean,
    isCurrentWeek: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = if (isSelected) {
        StyledTheme.colorScheme.onPrimary
    } else {
        StyledTheme.colorScheme.onSurfaceVariant
    }
    val content: @Composable RowScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StyledText(
                text = week.weekNumber.toString().padStart(2, '0'),
                modifier = Modifier.width(36.dp),
                color = contentColor,
            )
            DayOfWeek.entries.forEach { day ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    StyledText(
                        text = week.date(day).day.toString(),
                        style = StyledTheme.typography.bodySmall,
                        color = contentColor,
                    )
                }
            }
        }
    }

    StyledSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = StyledButtonDefaults.shape,
        color = if (isSelected) {
            StyledTheme.colorScheme.primary
        } else {
            StyledTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isCurrentWeek && !isSelected) 2.dp else 1.dp,
            color = if (isCurrentWeek || isSelected) {
                StyledTheme.colorScheme.primary
            } else {
                StyledTheme.colorScheme.outline
            },
        ),
    ) {
        StyledButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onClick,
            variant = StyledButton.Variant.Outlined,
            customization = StyledButtonDefaults.customize(
                border = Color.Transparent,
                borderThickness = 0.dp,
            ),
            content = content,
        )
    }
}
