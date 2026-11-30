package com.michaelflisar.composedialogs.styled

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.michaelflisar.composedialogs.dialogs.date.DatePickerDefaults
import kotlinx.datetime.DayOfWeek

@Immutable
class CalendarWeekConfig internal constructor(
    val years: IntRange,
    val formatterWeekDayLabel: @Composable (dayOfWeek: DayOfWeek) -> String,
    val formatterSelectedYear: @Composable (year: Int) -> String,
    val formatterYearSelectorList: @Composable (year: Int) -> String,
)

@Stable
object CalendarWeekDefaults {

    /**
     * Creates the configuration for [DialogCalendarWeek].
     *
     * ISO calendar weeks always start on Monday. The weekday formatter controls
     * the labels only; it does not change the week definition.
     *
     * @param years the range of ISO week-based years supported by the picker
     * @param formatterWeekDayLabel the label formatter for each weekday
     * @param formatterSelectedYear the formatter for the displayed year
     * @param formatterYearSelectorList the formatter for years in the selector
     */
    @Composable
    fun config(
        years: IntRange = 1900..2100,
        formatterWeekDayLabel: @Composable (dayOfWeek: DayOfWeek) -> String =
            DatePickerDefaults.config(years = years).formatterWeekDayLabel,
        formatterSelectedYear: @Composable (year: Int) -> String = { it.toString() },
        formatterYearSelectorList: @Composable (year: Int) -> String = { it.toString() },
    ) = CalendarWeekConfig(
        years = years,
        formatterWeekDayLabel = formatterWeekDayLabel,
        formatterSelectedYear = formatterSelectedYear,
        formatterYearSelectorList = formatterYearSelectorList,
    )
}
