# ComposeDialogs

The `composedialogs` integration module adapts the ComposeDialogs `ui-color`,
`ui-date`, `ui-frequency`, and `ui-time` picker composables to Styled controls.
The Styled picker dialogs do not require a global provider installation:

```kotlin
DialogColor(
    state = colorDialog,
    color = selectedColor,
    title = { StyledText("Choose a color") },
    buttons = doneButton(),
)
```

The `DialogColor`, `DialogDate`, `DialogDateRange`, `DialogCalendarWeek`,
`DialogFrequency`, and `DialogTime` APIs take a Styled `DialogState` and wrap
the picker content in a Styled dialog. The color, date, date-range, frequency,
and time pickers use the
`com.michaelflisar.composedialogs.styled.provider` implementations. The time
picker's AM/PM options use a vertically stacked Styled segmented control.

`DialogCalendarWeek` takes a `MutableState<CalendarWeek>`. `CalendarWeek` is
identified by an ISO week-based `year` and `weekNumber`; its `startDate` is the
Monday of that week, `date(dayOfWeek)` returns the date for a weekday within
that week, and `CalendarWeek.from(date)` finds the week containing a date. ISO
8601 fixes Monday as the first day of the week, so this picker does not allow a
different week start day. `CalendarWeekDefaults.config()` creates a
`CalendarWeekConfig` for the supported year range and weekday/year label
formatters. Its horizontal pager navigates between the configured years; each
year page lists its 52 or 53 weeks and opens at the currently selected week.
Tap the year to animate to a year selector; Back returns to the week list.
Selecting a year keeps the current week number where possible, clamping week 53
to week 52 when the target year has only 52 weeks. The initial week is scrolled
into view when the dialog opens; later week selections do not move the list.
The date picker's weekday label formatter is used by default, while the
supported year range is configured independently. An optional validator can
reject a selected week. Selecting a different year scrolls its best-matching
week into view.

`DialogDateRange` takes a `MutableState<DateRange>` from `ui-date` and displays
the range calendar with Styled cells and a selected-range button. The first
date starts a range, the second completes it, and selecting an earlier date
starts a new range. Pass a `Validator<LocalDate>` to disable dates that cannot
be selected as either endpoint. The range may be empty or have only a start
date until the user completes the selection.

`DialogDate` accepts a `DatePickerConfig` from `ui-date`, which can be created
with `DatePickerDefaults.config()` to define the supported years, localized
formatting, and picker behavior. Its `validator` defaults to
`rememberValidator(date.value)` and can reject selections while preserving the
current date. For example, return `ValidationResult.Invalid(...)` when the
candidate date is after today to prevent future dates from being selected. Its
optional `buttonToday` content defaults to the picker's localized Today label;
pass `null` to hide the button. In landscape, its title and icon move into the
picker content and the date-selection buttons are arranged vertically alongside
the calendar.

`DialogFrequency` takes one `MutableState<Frequency>` from
`ui-frequency`; the immutable frequency model contains its type, interval, and
type-specific date and time values. For example:

```kotlin
val frequency = remember {
    mutableStateOf<Frequency>(
        Frequency.Daily(time = LocalTime(8, 30), interval = 1),
    )
}

DialogFrequency(
    state = frequencyDialog,
    frequency = frequency,
)
```

Use `supportedTypes` to limit the available `Frequency.Type` choices. The
dialog tracks interval validation from the picker and disables its positive
action while the interval is invalid.

The `DialogInfo`, `DialogInput`, `DialogList`, `DialogMenu`, `DialogNumber`, and
`DialogProgress` APIs are
also composed from Styled controls. `DialogMenu` renders nested entries
as a list; each submenu starts with a back row that returns to the parent list.
