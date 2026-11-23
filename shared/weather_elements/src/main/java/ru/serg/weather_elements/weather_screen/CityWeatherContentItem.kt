package ru.serg.weather_elements.weather_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import ru.serg.designsystem.simple_items.DailyWeatherItem
import ru.serg.designsystem.theme.headerModifier
import ru.serg.designsystem.theme.headerStyle
import ru.serg.model.AirQuality
import ru.serg.model.DailyWeather
import ru.serg.model.HourlyWeather
import ru.serg.model.WeatherItem
import ru.serg.strings.R.string
import ru.serg.weather_elements.animatedBlur
import ru.serg.weather_elements.bottom_sheets.AirQualityBottomSheet
import ru.serg.weather_elements.bottom_sheets.DailyWeatherBottomSheet
import ru.serg.weather_elements.bottom_sheets.DialogContainer
import ru.serg.weather_elements.bottom_sheets.HourlyWeatherBottomSheet
import ru.serg.weather_elements.bottom_sheets.UviBottomSheet
import ru.serg.weather_elements.elements.AlertCardItem
import ru.serg.weather_elements.elements.HourlyWeatherItem
import ru.serg.weather_elements.elements.LocalTimeItem
import ru.serg.weather_elements.elements.SunriseSunsetItem
import ru.serg.weather_elements.elements.TodayWeatherCardItem
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityWeatherContentItem(
    weatherItem: WeatherItem,
    modifier: Modifier = Modifier,
) {
    val viewModel: CityWeatherContentItemViewModel = hiltViewModel()
    val hourlyWeatherListState = rememberLazyListState()

    val city = weatherItem.cityItem.name

    val columnState = rememberScrollState()

    val screenState by viewModel.screenState.collectAsStateWithLifecycle()

    var showUviDetailsBottomSheet by remember {
        mutableStateOf(false)
    }

    var showAqiDetailsBottomSheet by remember {
        mutableStateOf(false)
    }

    var showDailyWeatherBottomSheet by remember {
        mutableStateOf(false)
    }

    var dailyWeather: DailyWeather? by remember {
        mutableStateOf(null)
    }

    var showHourlyWeatherBottomSheet by remember {
        mutableStateOf(false)
    }

    var hourlyWeather: HourlyWeather? by remember {
        mutableStateOf(null)
    }

    var selectedUviValue: Double? by remember {
        mutableStateOf(null)
    }

    var selectedAirQuality: AirQuality? by remember {
        mutableStateOf(null)
    }

    val now: Instant = Clock.System.now()

    val offset by remember {
        mutableIntStateOf(TimeZone.currentSystemDefault().offsetAt(now).totalSeconds)
    }

    val hasTheSameTimeAsDevice = offset == weatherItem.cityItem.secondsOffset.toInt()

    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(columnState, true)
            .animatedBlur(sheetState.targetValue == SheetValue.Expanded)

    ) {
        Text(
            text = city,
            style = headerStyle,
            modifier = Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        if (!hasTheSameTimeAsDevice) {
            LocalTimeItem(weatherItem.cityItem.secondsOffset)
        }

        if (screenState.isAlertsEnabled) {
            weatherItem.alertList.forEach {
                AlertCardItem(
                    alertItem = it,
                    offsetSeconds = weatherItem.cityItem.secondsOffset
                )
            }
        }

        TodayWeatherCardItem(
            weatherItem = weatherItem.hourlyWeatherList.first(),
            units = screenState.units,
            lastUpdatedTime = weatherItem.cityItem.lastTimeUpdated,
            showUviInfo = {
                selectedUviValue = weatherItem.hourlyWeatherList.first().uvi
                showUviDetailsBottomSheet = true
            },
            showAqiInfo = {
                selectedAirQuality = weatherItem.hourlyWeatherList.first().airQuality
                showAqiDetailsBottomSheet = true
            }
        )

        val todayWeather = weatherItem.dailyWeatherList.first()

        SunriseSunsetItem(
            sunriseTime = todayWeather.sunrise,
            sunsetTime = todayWeather.sunset,
            offsetSeconds = weatherItem.cityItem.secondsOffset
        )

        Text(
            text = stringResource(id = string.hourly),
            style = headerStyle,
            modifier = Modifier
                .headerModifier()
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            state = hourlyWeatherListState,
        ) {
            val list =
                weatherItem.hourlyWeatherList
            items(list.size) {
                HourlyWeatherItem(
                    item = list[it],
                    units = screenState.units,
                    offsetSeconds = weatherItem.cityItem.secondsOffset
                ) {
                    hourlyWeather = list[it]
                    showHourlyWeatherBottomSheet = true
                }
            }
        }

        Text(
            text = stringResource(id = string.daily),
            style = headerStyle,
            modifier = Modifier
                .headerModifier()
                .padding(top = 12.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val list =
                weatherItem.dailyWeatherList
            list.forEach { daily ->

                DailyWeatherItem(item = daily, screenState.units) {
                    dailyWeather = daily
                    showDailyWeatherBottomSheet = true
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Spacer(Modifier.padding(WindowInsets.navigationBars.asPaddingValues()))
    }

    if (showDailyWeatherBottomSheet) {
        DialogContainer(
            onDismiss = { showDailyWeatherBottomSheet = false },
            sheetState = sheetState
        ) {

            dailyWeather?.let {

                DailyWeatherBottomSheet(
                    daily = it,
                    units = screenState.units,
                    offsetSeconds = weatherItem.cityItem.secondsOffset
                )
            }
        }
    }

    if (showHourlyWeatherBottomSheet) {
        DialogContainer(
            onDismiss = { showHourlyWeatherBottomSheet = false },
            sheetState = sheetState
        ) {
            val scope = rememberCoroutineScope()

            hourlyWeather?.let { hourly ->

                HourlyWeatherBottomSheet(
                    hourlyWeather = hourly,
                    units = screenState.units,
                    modifier = Modifier,
                    offsetSeconds = weatherItem.cityItem.secondsOffset,
                    showUvi = {
                        scope.launch {
                            selectedUviValue = hourly.uvi
                            showHourlyWeatherBottomSheet = false
                            showUviDetailsBottomSheet = true
                        }
                    },
                    showAqi = {
                        scope.launch {
                            selectedAirQuality = hourly.airQuality
                            showHourlyWeatherBottomSheet = false
                            showAqiDetailsBottomSheet = true
                        }
                    }
                )
            }
        }
    }

    if (showUviDetailsBottomSheet) {
        DialogContainer(
            onDismiss = { showUviDetailsBottomSheet = false },
            sheetState = sheetState
        ) {
            UviBottomSheet(
                value = selectedUviValue ?: weatherItem.hourlyWeatherList.first().uvi
            )
        }
    }

    if (showAqiDetailsBottomSheet) {
        DialogContainer(
            onDismiss = { showAqiDetailsBottomSheet = false },
            sheetState = sheetState
        ) {
            AirQualityBottomSheet(
                selectedAirQuality ?: weatherItem.hourlyWeatherList.first().airQuality
            )
        }
    }
}
