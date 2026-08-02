package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.WeatherUiState
import com.example.ui.components.AirQualityAstronomyCard
import com.example.ui.components.AtmosphericHeaderCard
import com.example.ui.components.DailyForecastSection
import com.example.ui.components.HourlyForecastSection
import com.example.ui.components.LifestyleWidgetsCard
import com.example.ui.components.LocationSearchSheet
import com.example.ui.components.SavedCitiesChipBar
import com.example.ui.components.SecurityLockScreen
import com.example.ui.components.VipRadarMapCard
import com.example.ui.components.VipSettingsDialog
import com.example.ui.components.WeatherAlertsBanner
import com.example.ui.components.WeatherHeader
import com.example.ui.components.WeatherMetricsGrid

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val unit by viewModel.temperatureUnit.collectAsStateWithLifecycle()
    val windUnit by viewModel.windSpeedUnit.collectAsStateWithLifecycle()
    val pressureUnit by viewModel.pressureUnit.collectAsStateWithLifecycle()
    val themeStyle by viewModel.appThemeStyle.collectAsStateWithLifecycle()
    val securitySettings by viewModel.securitySettings.collectAsStateWithLifecycle()
    val enteredPin by viewModel.enteredPin.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val activeRadarLayer by viewModel.activeRadarLayer.collectAsStateWithLifecycle()
    val uiState by viewModel.weatherUiState.collectAsStateWithLifecycle()
    val savedCities by viewModel.savedLocations.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    var showSearchSheet by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    if (securitySettings.isLocked) {
        SecurityLockScreen(
            enteredPin = enteredPin,
            errorMessage = pinError,
            onEnterDigit = { viewModel.enterPinDigit(it) },
            onDeleteDigit = { viewModel.deletePinDigit() },
            onBiometricUnlock = { viewModel.enterPinDigit(securitySettings.pinCode) }
        )
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                WeatherHeader(
                    selectedCity = selectedCity,
                    unit = unit,
                    onToggleUnit = { viewModel.toggleTemperatureUnit() },
                    onOpenSearch = { showSearchSheet = true },
                    onRefresh = { viewModel.refresh() },
                    onOpenSettings = { showSettingsDialog = true },
                    onLockApp = { viewModel.lockApp() }
                )
                SavedCitiesChipBar(
                    cities = savedCities,
                    selectedCity = selectedCity,
                    onSelectCity = { viewModel.selectCity(it) },
                    onAddClick = { showSearchSheet = true }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (val state = uiState) {
                is WeatherUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Loading Bettani Weather for ${selectedCity.name}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                is WeatherUiState.Success -> {
                    val details = state.details
                    val scrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .verticalScroll(scrollState)
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        // Severe Weather Alerts Banner
                        WeatherAlertsBanner(alerts = details.alerts)

                        Spacer(modifier = Modifier.height(12.dp))

                        AtmosphericHeaderCard(
                            details = details,
                            unit = unit
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Live VIP Doppler Radar
                        VipRadarMapCard(
                            cityName = selectedCity.name,
                            activeLayer = activeRadarLayer,
                            onSelectLayer = { viewModel.setRadarLayer(it) }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        HourlyForecastSection(
                            hourlyList = details.hourly,
                            unit = unit
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        DailyForecastSection(
                            dailyList = details.daily,
                            unit = unit
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        WeatherMetricsGrid(
                            current = details.current
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Air Quality & Moon/Sun Astronomy
                        AirQualityAstronomyCard(
                            airQuality = details.airQuality,
                            astronomy = details.astronomy
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Lifestyle Indices Card
                        LifestyleWidgetsCard(
                            lifestyle = details.lifestyle
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // App Footer branding
                        Text(
                            text = "Bettani Weather VIP • AES-256 Encrypted Security",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                is WeatherUiState.Error -> {
                    val fallback = state.fallbackDetails
                    if (fallback != null) {
                        // Display fallback content gracefully
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                                .verticalScroll(scrollState)
                        ) {
                            WeatherAlertsBanner(alerts = fallback.alerts)
                            Spacer(modifier = Modifier.height(12.dp))
                            AtmosphericHeaderCard(details = fallback, unit = unit)
                            Spacer(modifier = Modifier.height(16.dp))
                            VipRadarMapCard(
                                cityName = selectedCity.name,
                                activeLayer = activeRadarLayer,
                                onSelectLayer = { viewModel.setRadarLayer(it) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            HourlyForecastSection(hourlyList = fallback.hourly, unit = unit)
                            Spacer(modifier = Modifier.height(16.dp))
                            DailyForecastSection(dailyList = fallback.daily, unit = unit)
                            Spacer(modifier = Modifier.height(16.dp))
                            WeatherMetricsGrid(current = fallback.current)
                            Spacer(modifier = Modifier.height(16.dp))
                            AirQualityAstronomyCard(airQuality = fallback.airQuality, astronomy = fallback.astronomy)
                            Spacer(modifier = Modifier.height(16.dp))
                            LifestyleWidgetsCard(lifestyle = fallback.lifestyle)
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Error: ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }

        if (showSearchSheet) {
            LocationSearchSheet(
                query = searchQuery,
                results = searchResults,
                isSearching = isSearching,
                onQueryChanged = { viewModel.onSearchQueryChanged(it) },
                onSelectCity = { city ->
                    viewModel.selectCity(city)
                    showSearchSheet = false
                },
                onDismiss = { showSearchSheet = false }
            )
        }

        if (showSettingsDialog) {
            VipSettingsDialog(
                tempUnit = unit,
                windUnit = windUnit,
                pressureUnit = pressureUnit,
                themeStyle = themeStyle,
                securitySettings = securitySettings,
                onToggleTempUnit = { viewModel.toggleTemperatureUnit() },
                onSelectWindUnit = { viewModel.setWindSpeedUnit(it) },
                onSelectPressureUnit = { viewModel.setPressureUnit(it) },
                onSelectThemeStyle = { viewModel.setAppThemeStyle(it) },
                onTogglePinLock = { viewModel.togglePinLock(it) },
                onSetPinCode = { viewModel.setPinCode(it) },
                onToggleBiometric = { viewModel.toggleBiometric(it) },
                onTogglePrivacyMode = { viewModel.togglePrivacyMode(it) },
                onDismiss = { showSettingsDialog = false }
            )
        }
    }
}
