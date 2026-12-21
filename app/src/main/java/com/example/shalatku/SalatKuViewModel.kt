package com.example.shalatku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SalatKuSettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SalatKuViewModel(
    private val dao: PrayerLogDao,
    private val settingsRepository: SalatKuSettingsRepository,
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private val today: String get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    init {
        // Tahap 2: Room flow observation
        viewModelScope.launch {
            try {
                dao.observeByDate(today)
                    .catch { e -> e.printStackTrace() }
                    .collect { entries ->
                        val done = entries.filter { it.isDone }.map { it.prayerName }
                        _uiState.update { it.copy(donePrayers = done) }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Tahap 3: DataStore flow observation
        viewModelScope.launch {
            try {
                settingsRepository.roundSize
                    .catch { e -> e.printStackTrace() }
                    .collect { size ->
                        _uiState.update { it.copy(roundSize = size) }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadPrayers(shouldFail: Boolean = false, location: Pair<Double, Double>? = null) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                coroutineScope {
                    val prayersDeferred = async {
                        if (shouldFail) {
                            repository.getPrayersWithFailure()
                        } else if (location != null) {
                            repository.getPrayersFromApi(location.first, location.second)
                        } else {
                            repository.getPrayers()
                        }
                    }
                    val reminderDeferred = async { repository.getReminder() }
                    val qiblaDeferred = async {
                        val loc = location ?: Pair(-7.7956, 110.3695) // Yogyakarta default
                        repository.getQiblaDirection(loc.first, loc.second)
                    }

                    val prayers = prayersDeferred.await()
                    val reminder = reminderDeferred.await()
                    val qibla = qiblaDeferred.await()

                    _uiState.update {
                        it.copy(
                            prayers = prayers,
                            reminder = reminder,
                            qiblaDirection = qibla,
                            isLoading = false
                        )
                    }
                }
            } catch (e: IOException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Unknown error") }
            }
        }
    }

    fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = false) }
    }

    fun togglePrayer(name: String) {
        val isCurrentlyDone = _uiState.value.donePrayers.contains(name)
        viewModelScope.launch {
            try {
                dao.upsert(PrayerLogEntry(prayerName = name, date = today, isDone = !isCurrentlyDone))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearPrayers() {
        viewModelScope.launch {
            try {
                dao.clearDate(today)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDay = index) }
    }

    fun incrementTasbih() {
        _uiState.update { state ->
            val next = state.tasbihCount + 1
            if (next == state.roundSize) {
                state.copy(tasbihCount = 0, completedRounds = state.completedRounds + 1)
            } else {
                state.copy(tasbihCount = next)
            }
        }
    }

    fun resetTasbih() {
        _uiState.update { it.copy(tasbihCount = 0, completedRounds = 0) }
    }

    fun setRoundSize(size: Int) {
        _uiState.update { it.copy(roundSize = size, tasbihCount = 0) }
        viewModelScope.launch {
            try {
                settingsRepository.setRoundSize(size)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
