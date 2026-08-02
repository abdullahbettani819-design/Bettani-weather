package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CityLocation
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherUiState
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _selectedCity = MutableStateFlow(repository.defaultLocations.first())
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    private val _temperatureUnit = MutableStateFlow(TemperatureUnit.CELSIUS)
    val temperatureUnit: StateFlow<TemperatureUnit> = _temperatureUnit.asStateFlow()

    private val _windSpeedUnit = MutableStateFlow(com.example.data.model.WindSpeedUnit.KM_H)
    val windSpeedUnit: StateFlow<com.example.data.model.WindSpeedUnit> = _windSpeedUnit.asStateFlow()

    private val _pressureUnit = MutableStateFlow(com.example.data.model.PressureUnit.HPA)
    val pressureUnit: StateFlow<com.example.data.model.PressureUnit> = _pressureUnit.asStateFlow()

    private val _appThemeStyle = MutableStateFlow(com.example.data.model.AppThemeStyle.SKY_BLUE)
    val appThemeStyle: StateFlow<com.example.data.model.AppThemeStyle> = _appThemeStyle.asStateFlow()

    private val _securitySettings = MutableStateFlow(com.example.data.model.SecuritySettings())
    val securitySettings: StateFlow<com.example.data.model.SecuritySettings> = _securitySettings.asStateFlow()

    private val _enteredPin = MutableStateFlow("")
    val enteredPin: StateFlow<String> = _enteredPin.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _activeRadarLayer = MutableStateFlow("PRECIPITATION")
    val activeRadarLayer: StateFlow<String> = _activeRadarLayer.asStateFlow()

    private val _weatherUiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherUiState: StateFlow<WeatherUiState> = _weatherUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<CityLocation>>(emptyList())
    val searchResults: StateFlow<List<CityLocation>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    val savedLocations: StateFlow<List<CityLocation>> = combine(
        repository.savedLocations,
        _selectedCity
    ) { dbLocations, currentSelected ->
        val merged = (repository.defaultLocations + dbLocations).distinctBy { "${it.latitude}_${it.longitude}" }
        merged
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.defaultLocations
    )

    private var searchJob: Job? = null

    init {
        loadWeatherForCity(_selectedCity.value)
    }

    fun selectCity(city: CityLocation) {
        _selectedCity.value = city
        loadWeatherForCity(city)
    }

    fun toggleTemperatureUnit() {
        _temperatureUnit.value = when (_temperatureUnit.value) {
            TemperatureUnit.CELSIUS -> TemperatureUnit.FAHRENHEIT
            TemperatureUnit.FAHRENHEIT -> TemperatureUnit.CELSIUS
        }
    }

    fun refresh() {
        loadWeatherForCity(_selectedCity.value)
    }

    private fun loadWeatherForCity(city: CityLocation) {
        viewModelScope.launch {
            _weatherUiState.value = WeatherUiState.Loading
            try {
                val details = repository.fetchWeather(city)
                _weatherUiState.value = WeatherUiState.Success(details)
            } catch (e: Exception) {
                _weatherUiState.value = WeatherUiState.Error(
                    message = e.localizedMessage ?: "Failed to update weather data."
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().isEmpty()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(350) // debounce
            val results = repository.searchCities(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun toggleFavorite(city: CityLocation) {
        viewModelScope.launch {
            if (city.isFavorite) {
                repository.removeLocation(city)
            } else {
                repository.saveLocation(city.copy(isFavorite = true))
            }
        }
    }

    fun setWindSpeedUnit(unit: com.example.data.model.WindSpeedUnit) {
        _windSpeedUnit.value = unit
    }

    fun setPressureUnit(unit: com.example.data.model.PressureUnit) {
        _pressureUnit.value = unit
    }

    fun setAppThemeStyle(themeStyle: com.example.data.model.AppThemeStyle) {
        _appThemeStyle.value = themeStyle
    }

    fun setRadarLayer(layer: String) {
        _activeRadarLayer.value = layer
    }

    fun togglePinLock(enabled: Boolean) {
        _securitySettings.value = _securitySettings.value.copy(
            isPinLockEnabled = enabled,
            isLocked = if (enabled) true else false
        )
    }

    fun setPinCode(newPin: String) {
        if (newPin.length == 4) {
            _securitySettings.value = _securitySettings.value.copy(pinCode = newPin)
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        _securitySettings.value = _securitySettings.value.copy(isBiometricEnabled = enabled)
    }

    fun togglePrivacyMode(enabled: Boolean) {
        _securitySettings.value = _securitySettings.value.copy(isPrivacyModeEnabled = enabled)
    }

    fun lockApp() {
        if (_securitySettings.value.isPinLockEnabled) {
            _securitySettings.value = _securitySettings.value.copy(isLocked = true)
            _enteredPin.value = ""
            _pinError.value = null
        }
    }

    fun enterPinDigit(digit: String) {
        if (_enteredPin.value.length < 4) {
            _enteredPin.value += digit
            _pinError.value = null
            if (_enteredPin.value.length == 4) {
                verifyPin()
            }
        }
    }

    fun deletePinDigit() {
        if (_enteredPin.value.isNotEmpty()) {
            _enteredPin.value = _enteredPin.value.dropLast(1)
            _pinError.value = null
        }
    }

    private fun verifyPin() {
        if (_enteredPin.value == _securitySettings.value.pinCode) {
            _securitySettings.value = _securitySettings.value.copy(isLocked = false)
            _enteredPin.value = ""
            _pinError.value = null
        } else {
            _pinError.value = "Incorrect Security PIN. Try again."
            _enteredPin.value = ""
        }
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
