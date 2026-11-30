package com.michaelflisar.composedialogs.styled

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.michaelflisar.composedialogs.dialogs.date.DatePickerConfig
import com.michaelflisar.composedialogs.dialogs.date.DatePickerDefaults
import com.michaelflisar.composedialogs.dialogs.date.DateRange
import com.michaelflisar.composedialogs.dialogs.date.DateRangePicker
import com.michaelflisar.composedialogs.dialogs.date.rememberDateRangePickerState
import com.michaelflisar.composedialogs.styled.provider.DateUIProviderImpl
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.UpdateStyledThemeLocals
import com.michaelflisar.composestyled.classes.CustomColors
import com.michaelflisar.composestyled.isLandscape
import com.michaelflisar.composestyled.runtime.InternalComposeStyledApi
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledButtonDefaults
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledDialogDefaults
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.state.DialogState
import com.michaelflisar.composestyled.utils.Validator
import com.michaelflisar.composestyled.utils.rememberValidator
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * Shows the ComposeDialogs date-range picker in a Styled dialog.
 *
 * @param dateRange the selected date range state
 * @param config the date picker's formatting, behavior, and supported year range
 * @param validator validates dates selected as range endpoints
 */
@OptIn(InternalComposeStyledApi::class)
@Composable
fun DialogDateRange(
    state: DialogState,
    dateRange: MutableState<DateRange>,
    config: DatePickerConfig = DatePickerDefaults.config(),
    validator: Validator<LocalDate> = rememberValidator(
        dateRange.value.start ?: Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date,
    ),
    modifier: Modifier = Modifier,
    style: StyledDialog.Style = StyledDialogDefaults.style,
    properties: StyledDialog.Properties = StyledDialog.Properties(),
    title: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    buttons: StyledDialog.Buttons = StyledDialog.Buttons(),
    onDismissRequest: () -> Unit = state::dismiss,
) {
    val landscape = isLandscape
    val today = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    val validationDate = dateRange.value.end ?: dateRange.value.start ?: today
    LaunchedEffect(validationDate, validator) {
        validator.update(validationDate)
    }
    val dateValidator = remember(validator) {
        { date: LocalDate -> validator.check(date, updateError = false) }
    }
    val pickerState = key(state.visible) {
        rememberDateRangePickerState(
            dateRange = dateRange,
            config = config,
            dateValidator = dateValidator,
        )
    }

    StyledDialog(
        state = state,
        modifier = modifier,
        style = style,
        properties = properties,
        title = StyledDialogDefaults.title(
            icon.takeUnless { landscape },
            title.takeUnless { landscape },
        ),
        buttons = buttons,
        onDismissRequest = onDismissRequest,
        content = StyledDialogDefaults.content {
            if (state.visible) {
                if (landscape) {
                    Row {
                        Column {
                            if (icon != null) {
                                Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                                    icon()
                                }
                                Spacer(modifier = Modifier.height(StyledTheme.spacing.medium))
                            }
                            if (title != null) {
                                UpdateStyledThemeLocals(
                                    textStyle = StyledTheme.typography.headlineSmall,
                                ) {
                                    Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                                        title()
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            DateRangeSelectionButton(
                                dateRange = dateRange.value,
                                config = config,
                                enabled = pickerState.selectedDateEnabled,
                                onClick = pickerState::onSelectedDateClick,
                            )
                        }
                        Spacer(modifier = Modifier.width(StyledTheme.spacing.medium))
                        DateRangePicker(
                            uiProvider = DateUIProviderImpl,
                            state = pickerState,
                            config = config,
                            modifier = Modifier,
                        )
                    }
                } else {
                    Column {
                        DateRangeSelectionButton(
                            dateRange = dateRange.value,
                            config = config,
                            enabled = pickerState.selectedDateEnabled,
                            onClick = pickerState::onSelectedDateClick,
                        )
                        Spacer(modifier = Modifier.height(StyledTheme.spacing.medium))
                        DateRangePicker(
                            uiProvider = DateUIProviderImpl,
                            state = pickerState,
                            config = config,
                            modifier = Modifier,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun DateRangeSelectionButton(
    dateRange: DateRange,
    config: DatePickerConfig,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val startText = dateRange.start?.let { config.formatterSelectedDate(it) } ?: "..."
    val endText = dateRange.end?.let { config.formatterSelectedDate(it) } ?: "..."
    StyledButton(
        enabled = enabled,
        onClick = onClick,
        variant = StyledButton.Variant.Filled,
        customization = StyledButtonDefaults.customize(
            colors = CustomColors.Primary,
            disabledColors = CustomColors.Primary,
        ),
    ) {
        StyledText(
            text = "$startText - $endText",
            style = StyledTheme.typography.bodyMedium,
        )
    }
}
