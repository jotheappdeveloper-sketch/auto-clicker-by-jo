package com.jo.autoclicker

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import com.jo.autoclicker.service.BatteryFullAlarmService
import com.jo.autoclicker.service.VolumeLockService
import com.jo.autoclicker.ui.navigation.AppNavigation
import com.jo.autoclicker.ui.theme.AutoClickerTheme
import com.jo.autoclicker.util.AppLanguage
import com.jo.autoclicker.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var volumeLockRepository: VolumeLockRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AutoClickerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var startDestination by remember { mutableStateOf<String?>(null) }
                    var appLanguageCode by remember { mutableStateOf(AppLanguage.DEFAULT_CODE) }
                    val scope = rememberCoroutineScope()

                    LaunchedEffect(Unit) {
                        val onboardingCompleted = preferencesRepository.onboardingCompleted.first()
                        val savedLanguageCode = preferencesRepository.appLanguageCode.first()

                        // Start enabled background services
                        if (preferencesRepository.batteryFullAlarmEnabled.first()) {
                            val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { filter ->
                                this@MainActivity.registerReceiver(null, filter)
                            }
                            val chargePlug = batteryStatus?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
                            val isPlugged = chargePlug == BatteryManager.BATTERY_PLUGGED_USB || 
                                            chargePlug == BatteryManager.BATTERY_PLUGGED_AC || 
                                            chargePlug == BatteryManager.BATTERY_PLUGGED_WIRELESS

                            if (isPlugged) {
                                BatteryFullAlarmService.start(this@MainActivity)
                            }
                        }
                        
                        if (volumeLockRepository.getAllVolumeLockConfigs().any { it.isLocked }) {
                            VolumeLockService.start(this@MainActivity)
                        }

                        appLanguageCode = AppLanguage.normalize(savedLanguageCode)
                        startDestination = when {
                            onboardingCompleted -> "home"
                            savedLanguageCode.isBlank() -> "language_select"
                            else -> "welcome"
                        }
                    }

                    startDestination?.let { destination ->
                        val localizedContext = remember(appLanguageCode) {
                            LocaleHelper.localizedContext(this@MainActivity, appLanguageCode)
                        }

                        CompositionLocalProvider(LocalContext provides localizedContext) {
                            AppNavigation(
                                startDestination = destination,
                                currentLanguageCode = appLanguageCode,
                                onLanguageSelected = { languageCode ->
                                    val normalizedCode = AppLanguage.normalize(languageCode)
                                    appLanguageCode = normalizedCode
                                    scope.launch {
                                        preferencesRepository.setAppLanguageCode(normalizedCode)
                                    }
                                },
                                onCompleteOnboarding = {
                                    scope.launch {
                                        preferencesRepository.setOnboardingCompleted(true)
                                        preferencesRepository.setAccessibilityDisclosureAccepted(true)
                                        preferencesRepository.setOverlayDisclosureAccepted(true)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
