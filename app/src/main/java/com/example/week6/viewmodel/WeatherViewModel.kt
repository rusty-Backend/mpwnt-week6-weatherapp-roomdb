package com.example.week6.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.week6.data.local.AppDatabase
import com.example.week6.data.local.WeatherEntity
import com.example.week6.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WeatherRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = WeatherRepository(database.weatherDao())
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Initial)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _cachedWeather = MutableStateFlow<List<WeatherEntity>>(emptyList())
    val cachedWeather: StateFlow<List<WeatherEntity>> = _cachedWeather.asStateFlow()

    sealed class UiState {
        object Initial : UiState()
        object Loading : UiState()
        data class Success(
            val weather: WeatherEntity,
            val isFromCache: Boolean
        ) : UiState()
        data class Error(val message: String) : UiState()
    }

    init {
        // Observe all cached weather from Room database
        viewModelScope.launch {
            repository.getAllWeather().collect { weatherList ->
                _cachedWeather.value = weatherList
            }
        }
    }

    fun fetchWeather(city: String) {
        if (city.isBlank()) {
            _uiState.value = UiState.Error("Anna kaupungin nimi")
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading

            repository.getWeather(city)
                .onSuccess { (weather, isFromCache) ->
                    _uiState.value = UiState.Success(weather, isFromCache)
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(
                        exception.message ?: "Tuntematon virhe"
                    )
                }
        }
    }

    fun deleteWeather(cityName: String) {
        viewModelScope.launch {
            repository.deleteWeather(cityName)

            // Reset UI if deleted city was being displayed
            val currentState = _uiState.value
            if (currentState is UiState.Success &&
                currentState.weather.cityName.equals(cityName, ignoreCase = true)) {
                _uiState.value = UiState.Initial
            }
        }
    }

    fun clearAllCache() {
        viewModelScope.launch {
            repository.clearAllWeather()
            _uiState.value = UiState.Initial
        }
    }
}