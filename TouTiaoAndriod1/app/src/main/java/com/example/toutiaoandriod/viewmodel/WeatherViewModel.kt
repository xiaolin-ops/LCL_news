package com.example.toutiaoandriod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toutiaoandriod.model.Resource
import com.example.toutiaoandriod.model.Weather
import com.example.toutiaoandriod.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WeatherState {
    data object Loading : WeatherState()
    data class Success(val weather: Weather) : WeatherState()
    data class Error(val message: String) : WeatherState()
}

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {

    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    init {
        fetchWeather()
    }

    fun fetchWeather() {
        _weatherState.value = WeatherState.Loading
        viewModelScope.launch {
            when (val result = repository.getWeather()) {
                is Resource.Success -> {
                    _weatherState.value = WeatherState.Success(result.data)
                }
                is Resource.Error -> {
                    _weatherState.value = WeatherState.Error(result.message)
                }
                is Resource.Loading -> {
                    _weatherState.value = WeatherState.Loading
                }
            }
        }
    }

    class Factory(private val context: android.content.Context? = null, private val repository: WeatherRepository? = null) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WeatherViewModel(repository ?: WeatherRepository()) as T
        }
    }
}
