package com.michaelflisar.composedialogs.styled

import androidx.compose.runtime.Immutable
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * An ISO-8601 calendar week identified by its week-based year and week number.
 *
 * @property year the ISO week-based year
 * @property weekNumber the week number within [year]
 * @property startDate the Monday that starts this week
 */
@Immutable
data class CalendarWeek(
    val year: Int,
    val weekNumber: Int,
) {
    init {
        require(weekNumber in 1..weekCountInIsoYear(year)) {
            "Week $weekNumber is not valid for ISO year $year."
        }
    }

    val startDate: LocalDate
        get() = isoYearStart(year).plus((weekNumber - 1L) * 7, DateTimeUnit.DAY)

    /** Returns the date in this week for [dayOfWeek]. */
    fun date(dayOfWeek: DayOfWeek): LocalDate {
        val weekStart = startDate
        val dayOffset =
            (dayOfWeek.ordinal - weekStart.dayOfWeek.ordinal + 7) % 7
        return weekStart.plus(dayOffset.toLong(), DateTimeUnit.DAY)
    }

    companion object {
        /** Returns the ISO calendar week containing [date]. */
        fun from(date: LocalDate): CalendarWeek {
            val weekStart = date.firstDateOfCalendarWeek()
            val year = weekStart.plus(3, DateTimeUnit.DAY).year
            val firstWeekStart = isoYearStart(year)
            val weekNumber =
                ((weekStart.toEpochDays() - firstWeekStart.toEpochDays()) / 7 + 1).toInt()
            return CalendarWeek(year = year, weekNumber = weekNumber)
        }
    }
}

internal fun weeksInIsoYear(year: Int): List<CalendarWeek> =
    List(weekCountInIsoYear(year)) { weekNumber ->
        CalendarWeek(year = year, weekNumber = weekNumber + 1)
    }

internal fun bestWeekForYear(year: Int, selectedWeekNumber: Int): CalendarWeek =
    CalendarWeek(
        year = year,
        weekNumber = selectedWeekNumber.coerceIn(1, weekCountInIsoYear(year)),
    )

private fun weekCountInIsoYear(year: Int): Int {
    val firstWeekStart = isoYearStart(year)
    val lastWeekStart = LocalDate(year, 12, 28).firstDateOfCalendarWeek()
    return ((lastWeekStart.toEpochDays() - firstWeekStart.toEpochDays()) / 7 + 1).toInt()
}

private fun isoYearStart(year: Int): LocalDate =
    LocalDate(year, 1, 4).firstDateOfCalendarWeek()

private fun LocalDate.firstDateOfCalendarWeek(): LocalDate =
    minus(dayOfWeek.ordinal.toLong(), DateTimeUnit.DAY)
