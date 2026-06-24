package com.fieldsboro.tides.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fieldsboro.tides.data.DayTides
import com.fieldsboro.tides.data.TideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val month: YearMonth = YearMonth.now(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val days: Map<LocalDate, DayTides> = emptyMap(),
)

class TideViewModel(
    private val repository: TideRepository = TideRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadMonth(_uiState.value.month)
    }

    fun showPreviousMonth() = loadMonth(_uiState.value.month.minusMonths(1))

    fun showNextMonth() = loadMonth(_uiState.value.month.plusMonths(1))

    fun retry() = loadMonth(_uiState.value.month)

    /** Look up the tide details for a date so the detail screen can render them. */
    fun dayFor(date: LocalDate): DayTides? = _uiState.value.days[date]

    private fun loadMonth(month: YearMonth) {
        _uiState.update {
            it.copy(month = month, isLoading = true, errorMessage = null)
        }
        viewModelScope.launch {
            runCatching { repository.loadMonth(month) }
                .onSuccess { days ->
                    _uiState.update {
                        // Guard against an out-of-order response for a month the
                        // user has already navigated away from.
                        if (it.month == month) {
                            it.copy(isLoading = false, days = days, errorMessage = null)
                        } else {
                            it
                        }
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        if (it.month == month) {
                            it.copy(
                                isLoading = false,
                                errorMessage = throwable.message ?: "Could not load tide data.",
                            )
                        } else {
                            it
                        }
                    }
                }
        }
    }
}
