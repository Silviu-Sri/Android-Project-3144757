/*
 Starts the app, applies the chosen language, and coordinates
 the screens, weather, plant state and sensor actions.
 */

/*
App Reset
Pc: & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell pm clear com.griffith.androidproject_3144757
Laptop: & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell pm clear com.griffith.androidproject_3144757
 */
package com.griffith.androidproject_3144757

import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import java.util.Locale
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.griffith.androidproject_3144757.pages.Weather
import com.griffith.androidproject_3144757.pages.WeatherRepository
import com.griffith.androidproject_3144757.pages.currentWeatherLocation
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import com.griffith.androidproject_3144757.ui.theme.AndroidProject3144757Theme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.graphics.BitmapFactory
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource

import com.griffith.androidproject_3144757.pages.PlantScreen
import com.griffith.androidproject_3144757.pages.PlantWeatherTitle
import com.griffith.androidproject_3144757.model.PlantState
import com.griffith.androidproject_3144757.model.STARTING_LEAVES
import com.griffith.androidproject_3144757.pages.PhotoJournalScreen
import com.griffith.androidproject_3144757.pages.SettingsScreen
import com.griffith.androidproject_3144757.pages.ShopScreen
import com.griffith.androidproject_3144757.pages.InventoryScreen
import com.griffith.androidproject_3144757.pages.supportedLanguages
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    private var musicPlayer: android.media.MediaPlayer? = null
    private val soundPool = android.media.SoundPool.Builder().setMaxStreams(3).build()
    private val toolSounds by lazy {
        mapOf("trowel" to soundPool.load(this, R.raw.trowel, 1), "watering_can" to soundPool.load(this, R.raw.watering, 1), "scissors" to soundPool.load(this, R.raw.scissors, 1))
    }

    fun playToolSound(itemId: String) {
        val soundId = when (itemId) {
            "water" -> "watering_can"
            "fertilizer" -> "trowel"
            else -> itemId
        }
        val sound = toolSounds[soundId] ?: return
        val volume = getSharedPreferences("settings", MODE_PRIVATE).getFloat("sounds_volume", 50f).coerceIn(0f, 100f) / 100f
        soundPool.play(sound, volume, volume, 1, 0, 1f)
    }
    private val musicPreferenceListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "music_volume") updateMusicVolume()
    }

    private fun updateMusicVolume() {
        val volume = getSharedPreferences("settings", MODE_PRIVATE).getFloat("music_volume", 30f).coerceIn(0f, 100f) / 100f
        musicPlayer?.setVolume(volume, volume)
    }

    private fun playTrack() {
        musicPlayer?.release()
        musicPlayer = null
        musicPlayer = android.media.MediaPlayer.create(this, R.raw.themesong_1)?.also { player ->
            player.isLooping = true
        }
        updateMusicVolume()
        musicPlayer?.start()
    }

    override fun onStart() {
        super.onStart()
        toolSounds // Load effects before they are needed.
        getSharedPreferences("settings", MODE_PRIVATE).registerOnSharedPreferenceChangeListener(musicPreferenceListener)
        if (musicPlayer == null) playTrack() else musicPlayer?.start()
    }

    override fun onStop() {
        musicPlayer?.pause()
        getSharedPreferences("settings", MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(musicPreferenceListener)
        super.onStop()
    }

    override fun onDestroy() {
        musicPlayer?.release()
        musicPlayer = null
        soundPool.release()
        super.onDestroy()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences = getSharedPreferences("settings", MODE_PRIVATE)
            var languageTag by rememberSaveable {
                mutableStateOf(preferences.getString("language", resources.configuration.locales[0].toLanguageTag())!!)
            }
            var languageChosen by rememberSaveable { mutableStateOf(preferences.contains("language")) }
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag(languageTag))
            }
            val localizedContext = createConfigurationContext(configuration)

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides configuration,
                LocalActivity provides this@MainActivity,
                LocalActivityResultRegistryOwner provides this@MainActivity
            ) {
                AndroidProject3144757Theme {
                    if (!languageChosen) {
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = {},
                            title = { Text(stringResource(R.string.choose_language)) },
                            text = {
                                Column {
                                    supportedLanguages.forEach { (code, label) ->
                                        androidx.compose.material3.TextButton(
                                            onClick = {
                                                preferences.edit { putString("language", code) }
                                                languageTag = code
                                                languageChosen = true
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text(label) }
                                    }
                                }
                            },
                            confirmButton = {}
                        )
                    } else {
                        MainScreen(onLanguageChange = { language ->
                            preferences.edit { putString("language", language) }
                            languageTag = language
                        })
                    }
                }
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onLanguageChange: (String) -> Unit) {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    val weatherPreferences = LocalContext.current.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
    var introSeen by rememberSaveable {
        mutableStateOf(weatherPreferences.getBoolean("intro_seen", false))
    }
    var useCurrentLocation by rememberSaveable {
        mutableStateOf(weatherPreferences.getBoolean("weather_use_current_location", false))
    }
    var fixedLocationName by remember { mutableStateOf(weatherPreferences.getString("plant_location_name", null)) }
    var locationRefresh by remember { mutableIntStateOf(0) }
    var currentLocationName by remember { mutableStateOf<String?>(null) }
    val locationLocale = LocalConfiguration.current.locales[0]
    var isDay by rememberSaveable { mutableStateOf(true) }
    var weather by remember { mutableStateOf<Weather?>(null) }
    var loading by remember { mutableStateOf(true) }
    var plantState by remember { mutableStateOf<PlantState?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val speakerUsedAt = plantState?.toolUsedAt?.get("speaker")
    var speakerActive by remember { mutableStateOf(false) }
    LaunchedEffect(lifecycleOwner, speakerUsedAt) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val now = System.currentTimeMillis()
            val elapsed = speakerUsedAt?.let { now - it }
            speakerActive = elapsed != null && elapsed in 0 until 3 * 3_600_000L
            if (speakerActive && elapsed != null) {
                delay(3 * 3_600_000L - elapsed)
                speakerActive = false
            }
        }
    }
    val plantImageResource = when {
        (plantState?.inventory?.get("speaker") ?: 0) <= 0 -> R.drawable.background
        speakerActive -> R.drawable.background_speaker_on
        else -> R.drawable.background_speaker_off
    }
    val plantStage = plantState?.growthStage ?: 1
    val plantStageResource = plantImageFor(plantStage, plantState?.leafCount ?: 0)
    val coroutineScope = rememberCoroutineScope()
    var journalRefresh by remember { mutableIntStateOf(0) }
    var shakeSaving by remember { mutableStateOf(false) }
    var usingTool by remember { mutableStateOf(false) }
    val journalContext = LocalContext.current
    val cooldownResources = LocalResources.current
    val activity = LocalActivity.current as? MainActivity
    val currentSuns = plantState?.suns ?: STARTING_LEAVES
    val contextForPlant = LocalContext.current.applicationContext
    val plantRepository = remember(contextForPlant) {
        com.griffith.androidproject_3144757.model.PlantRepository(contextForPlant)
    }

    // Both inventory taps and the tilt gesture use the same guarded save operation.
    val useTool: (String) -> Unit = { itemId ->
        if (!usingTool) {
            usingTool = true
            coroutineScope.launch {
                try {
                    plantState = plantRepository.useTool(itemId, weather)
                    activity?.playToolSound(itemId)
                    android.widget.Toast.makeText(journalContext, R.string.tool_used, android.widget.Toast.LENGTH_SHORT).show()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (cooldown: com.griffith.androidproject_3144757.model.ToolCooldownException) {
                    val minutes = ((cooldown.remainingMillis + 59_999L) / 60_000L).toInt()
                    android.widget.Toast.makeText(journalContext, cooldownResources.getString(R.string.tool_cooldown, minutes), android.widget.Toast.LENGTH_SHORT).show()
                } catch (error: Exception) {
                    android.util.Log.e("PlantProgress", "Unable to use tool", error)
                    android.widget.Toast.makeText(journalContext, R.string.tool_use_error, android.widget.Toast.LENGTH_SHORT).show()
                } finally {
                    usingTool = false
                }
            }
        }
    }

    com.griffith.androidproject_3144757.pages.DetectRightTilt {
        if ((plantState?.inventory?.get("watering_can") ?: 0) > 0) {
            useTool("watering_can")
        }
    }

    if (!introSeen) {
        com.griffith.androidproject_3144757.pages.IntroDialog {
            weatherPreferences.edit { putBoolean("intro_seen", true) }
            introSeen = true
        }
    } else if (fixedLocationName == null) {
        com.griffith.androidproject_3144757.pages.PlantLocationDialog { place ->
            weatherPreferences.edit {
                putString("plant_location_name", place.name)
                putString("plant_location_latitude", place.latitude.toString())
                putString("plant_location_longitude", place.longitude.toString())
            }
            fixedLocationName = place.name
            locationRefresh++
        }
    }

    // Restart weather collection when the location or language changes; pause it when the screen stops.
    LaunchedEffect(lifecycleOwner, useCurrentLocation, locationRefresh, fixedLocationName, locationLocale) {
        currentLocationName = null
        weather = null
        loading = true
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            plantState = plantRepository.read()
            while (true) {
                loading = true
                try {
                    val result = if (useCurrentLocation) {
                        val location = currentWeatherLocation(contextForPlant)
                            ?: throw java.io.IOException("Location unavailable")
                        currentLocationName = com.griffith.androidproject_3144757.pages.currentLocationName(
                            contextForPlant, location, locationLocale
                        )
                        WeatherRepository.fetch(location.latitude, location.longitude)
                    } else {
                        val latitude = weatherPreferences.getString("plant_location_latitude", null)?.toDoubleOrNull()
                            ?: throw java.io.IOException("Plant location not selected")
                        val longitude = weatherPreferences.getString("plant_location_longitude", null)?.toDoubleOrNull()
                            ?: throw java.io.IOException("Plant location not selected")
                        WeatherRepository.fetch(latitude, longitude)
                    }
                    weather = result
                    isDay = result.isDay
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    android.util.Log.e("Weather", "Unable to obtain location or fetch weather", error)
                    weather = null
                } finally {
                    loading = false
                }
                try {
                    plantState = plantRepository.update(weather)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: java.io.IOException) {
                    android.util.Log.e("PlantProgress", "Unable to save plant progress", error)
                }
                delay(10.minutes)
            }
        }
    }

    val resources = LocalResources.current
    val bottomSkyBitmap = remember(isDay, resources) {
        val resId = if (isDay) R.drawable.clear_sky_bottom else R.drawable.clear_sky_night_bottom
        BitmapFactory.decodeResource(resources, resId).asImageBitmap()
    }

    val skyBitmaps = remember(isDay, weather?.condition, resources) {
        val skyResources = when (weather?.condition) {
            com.griffith.androidproject_3144757.pages.WeatherCondition.THUNDERSTORM ->
                if (isDay) listOf(R.drawable.thunder_sky_1, R.drawable.thunder_sky_2, R.drawable.thunder_sky_3)
                else listOf(R.drawable.thunder_sky_night_1, R.drawable.thunder_sky_night_2, R.drawable.thunder_sky_night_3)
            com.griffith.androidproject_3144757.pages.WeatherCondition.RAIN,
            com.griffith.androidproject_3144757.pages.WeatherCondition.FREEZING_RAIN ->
                if (isDay) listOf(R.drawable.rain_sky_1, R.drawable.rain_sky_2, R.drawable.rain_sky_3)
                else listOf(R.drawable.rain_sky_night_1, R.drawable.rain_sky_night_2, R.drawable.rain_sky_night_3)
            com.griffith.androidproject_3144757.pages.WeatherCondition.SNOW ->
                if (isDay) listOf(R.drawable.snow_sky_1, R.drawable.snow_sky_2, R.drawable.snow_sky_3)
                else listOf(R.drawable.snow_sky_night_1, R.drawable.snow_sky_night_2, R.drawable.snow_sky_night_3)
            com.griffith.androidproject_3144757.pages.WeatherCondition.PARTLY_CLOUDY ->
                if (isDay) listOf(R.drawable.part_cloudy_sky_1, R.drawable.part_cloudy_sky_2, R.drawable.part_cloudy_sky_3)
                else listOf(R.drawable.part_cloudy_sky_night_1, R.drawable.part_cloudy_sky_night_2, R.drawable.part_cloudy_sky_night_3)
            com.griffith.androidproject_3144757.pages.WeatherCondition.CLOUDY,
            com.griffith.androidproject_3144757.pages.WeatherCondition.DRIZZLE ->
                if (isDay) listOf(R.drawable.cloudy_sky_1, R.drawable.cloudy_sky_2, R.drawable.cloudy_sky_3)
                else listOf(R.drawable.cloudy_sky_night_1, R.drawable.cloudy_sky_night_2, R.drawable.cloudy_sky_night_3)
            com.griffith.androidproject_3144757.pages.WeatherCondition.FOG ->
                if (isDay) listOf(R.drawable.fog_day_1, R.drawable.fog_day_2, R.drawable.fog_day_3)
                else listOf(R.drawable.fog_night_1, R.drawable.fog_night_2, R.drawable.fog_night_3)
            else ->
                if (isDay) listOf(R.drawable.clear_sky_1, R.drawable.clear_sky_2, R.drawable.clear_sky_3)
                else listOf(R.drawable.clear_sky_night_1, R.drawable.clear_sky_night_2, R.drawable.clear_sky_night_3)
        }
        skyResources.map { BitmapFactory.decodeResource(resources, it).asImageBitmap() }
    }

    var sceneSize by remember { mutableStateOf(IntSize.Zero) }
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    val locationLabel = if (useCurrentLocation) currentLocationName ?: stringResource(R.string.weather_current_location) else fixedLocationName.orEmpty()
    val currentWeather = weather
    val heading = if (!loading && currentWeather != null) locationLabel + " · " + stringResource(R.string.weather_temperature, currentWeather.temperatureCelsius) else locationLabel
    val conditions = when {
        loading -> stringResource(R.string.weather_loading)
        currentWeather != null -> stringResource(if (currentWeather.isDay) R.string.weather_day else R.string.weather_night) + " · " + stringResource(currentWeather.condition.label)
        else -> stringResource(if (useCurrentLocation) R.string.weather_location_unavailable else R.string.weather_unavailable)
    }
    // Capture the current scene and weather labels for the journal.
    val captureScene = {
        com.griffith.androidproject_3144757.pages.renderJournalScene(
            journalContext, sceneSize.width, sceneSize.height, density, skyBitmaps, heading, conditions, plantStageResource, plantImageResource
        )
    }
    com.griffith.androidproject_3144757.pages.DetectShake {
        if (!shakeSaving) {
            shakeSaving = true
            coroutineScope.launch {
                try {
                    val saved = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        com.griffith.androidproject_3144757.pages.saveNextJournalPhoto(journalContext, captureScene)
                    }
                    if (saved) journalRefresh++
                    android.widget.Toast.makeText(journalContext, if (saved) R.string.journal_shake_saved else R.string.journal_full, android.widget.Toast.LENGTH_SHORT).show()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    android.widget.Toast.makeText(journalContext, R.string.journal_save_error, android.widget.Toast.LENGTH_SHORT).show()
                } finally {
                    shakeSaving = false
                }
            }
        }
    }

    val titles = listOf(
        stringResource(R.string.plant),
        stringResource(R.string.inventory),
        stringResource(R.string.shop),
        stringResource(R.string.photo_journal),
        stringResource(R.string.settings)
    )
    val icons = listOf(
        R.drawable.plant,
        R.drawable.baseline_warehouse_24,
        R.drawable.shop,
        R.drawable.photo,
        R.drawable.settings
    )

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val canvasHeight = size.height
                        val canvasWidth = size.width
                        var currentX = 0f
                        var index = 0
                        while (currentX < canvasWidth && skyBitmaps.isNotEmpty()) {
                            val bmp = skyBitmaps[index % skyBitmaps.size]
                            if (bmp.height > 0) {
                                val scale = canvasHeight / bmp.height
                                val scaledWidth = bmp.width * scale
                                drawImage(
                                    image = bmp,
                                    dstOffset = IntOffset(currentX.toInt(), 0),
                                    dstSize = IntSize(scaledWidth.toInt(), canvasHeight.toInt())
                                )
                                currentX += scaledWidth
                            }
                            index++
                        }
                    }
            ) {
                TopAppBar(
                    title = {
                        if (selectedTab == 0) {
                            PlantWeatherTitle(weather = weather, loading = loading, useCurrentLocation = useCurrentLocation, fixedLocationName = fixedLocationName.orEmpty(), currentLocationName = currentLocationName, onRefreshLocation = { locationRefresh++ })
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .height(
                        48.dp + NavigationBarDefaults.windowInsets
                            .asPaddingValues().calculateBottomPadding()
                    )
                    .drawBehind {
                        val canvasHeight = size.height
                        val canvasWidth = size.width
                        if (bottomSkyBitmap.height > 0) {
                            val scale = canvasHeight / bottomSkyBitmap.height
                            val scaledWidth = bottomSkyBitmap.width * scale

                            var currentX = 0f
                            while (currentX < canvasWidth) {
                                drawImage(
                                    image = bottomSkyBitmap,
                                    dstOffset = IntOffset(currentX.toInt(), 0),
                                    dstSize = IntSize(scaledWidth.toInt(), canvasHeight.toInt())
                                )
                                currentX += scaledWidth
                            }
                        }
                        drawRect(
                            color = Color.Black.copy(alpha = 0.35f),
                            size = size
                        )
                    },
                containerColor = Color.Transparent
            ) {
                titles.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        icon = {
                            Icon(
                                painter = painterResource(icons[index]),
                                contentDescription = title,
                                tint = if (selectedTab == index) Color(0xFFFFEE55) else Color.White
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .onSizeChanged { sceneSize = it },
            contentAlignment = Alignment.Center
        ) {
            when (selectedTab) {
                0 -> PlantScreen(
                    plantState = plantState,
                    sunsCount = currentSuns,
                    plantImageResource = plantImageResource,
                    plantStageResource = plantStageResource,
                    isDay = isDay,
                    skyBitmaps = skyBitmaps
                )
                1 -> InventoryScreen(
                    inventory = plantState?.inventory ?: emptyMap(),
                    toolUsedAt = plantState?.toolUsedAt ?: emptyMap(),
                    loaded = plantState != null,
                    usingTool = usingTool,
                    onUseTool = useTool
                )
                2 -> ShopScreen(
                    sunsCount = currentSuns,
                    inventory = plantState?.inventory ?: emptyMap(),
                    plantStage = plantStage,
                    onBuyItem = if (plantState == null) null else { itemId, cost ->
                        coroutineScope.launch {
                            try {
                                plantState = plantRepository.buyItem(itemId, cost)
                            } catch (error: java.io.IOException) {
                                android.util.Log.e("PlantProgress", "Unable to save purchase", error)
                            }
                        }
                    }
                )
                3 -> PhotoJournalScreen(captureScene = captureScene, refreshVersion = journalRefresh)
                4 -> SettingsScreen(
                    onLanguageChange = onLanguageChange,
                    useCurrentLocation = useCurrentLocation,
                    plantStage = plantStage,
                    leafCount = plantState?.leafCount ?: 0,
                    onLeafCountChange = { leaves ->
                        coroutineScope.launch {
                            try {
                                plantState = plantRepository.setLeafCount(leaves)
                            } catch (error: java.io.IOException) {
                                android.util.Log.e("PlantProgress", "Unable to save leaf count", error)
                            }
                        }
                    },
                    onPlantStageChange = { stage ->
                        coroutineScope.launch {
                            try {
                                plantState = plantRepository.setStage(stage)
                            } catch (error: java.io.IOException) {
                                android.util.Log.e("PlantProgress", "Unable to save plant stage", error)
                            }
                        }
                    },
                    onWeatherLocationChange = { enabled ->
                        weatherPreferences.edit { putBoolean("weather_use_current_location", enabled) }
                        useCurrentLocation = enabled
                        locationRefresh++
                    }
                )
            }
        }
    }
}