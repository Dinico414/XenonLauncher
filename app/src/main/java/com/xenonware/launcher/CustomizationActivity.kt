package com.xenonware.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import com.xenonware.launcher.data.SharedPreferenceManager
import com.xenonware.launcher.ui.layouts.settings.CustomizationLayout
import com.xenonware.launcher.util.FontAxes
import com.xenonware.launcher.util.FontType
import com.xenonware.launcher.ui.theme.ScreenEnvironment
import com.xenonware.launcher.util.createCustomFontFamily
import com.xenonware.launcher.viewmodel.SettingsViewModel

class CustomizationActivity : ComponentActivity() {

    private val sharedPreferenceManager by lazy { SharedPreferenceManager(application) }
    private lateinit var settingsViewModel: SettingsViewModel

    private var themePreferenceState by mutableIntStateOf(0)
    private var blackedOutModeState by mutableStateOf(false)
    private var coverThemeEnabledState by mutableStateOf(false)
    private var coverDisplaySizeState by mutableStateOf(IntSize.Zero)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        settingsViewModel = ViewModelProvider(
            this,
            SettingsViewModel.SettingsViewModelFactory(application)
        )[SettingsViewModel::class.java]

        themePreferenceState = sharedPreferenceManager.theme
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize

        setContent {
            val currentContainerSize = LocalWindowInfo.current.containerSize

            val vmThemePref by settingsViewModel.currentThemeIndex.collectAsState()
            val vmBlackedOut by settingsViewModel.blackedOutModeEnabled.collectAsState()
            val vmCoverThemeEnabled by settingsViewModel.enableCoverTheme.collectAsState()
            val vmCoverDisplaySize by settingsViewModel.coverDisplaySize.collectAsState()

            LaunchedEffect(vmThemePref) { themePreferenceState = vmThemePref }
            LaunchedEffect(vmBlackedOut) { blackedOutModeState = vmBlackedOut }
            LaunchedEffect(vmCoverThemeEnabled) { coverThemeEnabledState = vmCoverThemeEnabled }
            LaunchedEffect(vmCoverDisplaySize) { coverDisplaySizeState = vmCoverDisplaySize }

            val themePref = themePreferenceState
            val blackedOut = blackedOutModeState
            val coverThemeEnabled = coverThemeEnabledState
            val coverDisplaySize = coverDisplaySizeState

            val applyCoverTheme = remember(currentContainerSize, coverThemeEnabled, coverDisplaySize) {
                settingsViewModel.applyCoverTheme(currentContainerSize)
            }

            val fontType by settingsViewModel.fontType.collectAsState()
            val mainFontType by settingsViewModel.mainFontType.collectAsState()
            val robotoSettings by settingsViewModel.robotoFlexSettings.collectAsState()
            val googleSansSettings by settingsViewModel.googleSansFlexSettings.collectAsState()

            val customFontFamily = remember(fontType, robotoSettings, googleSansSettings) {
                createCustomFontFamily(
                    fontType = FontType.fromId(fontType),
                    robotoSettings = FontAxes.parseSettings(
                        robotoSettings,
                        FontAxes.ROBOTO_FLEX_AXES
                    ),
                    googleSansSettings = FontAxes.parseSettings(
                        googleSansSettings,
                        FontAxes.GOOGLE_SANS_AXES
                    )
                )
            }

            val customMainFontFamily = remember(mainFontType, robotoSettings, googleSansSettings) {
                createCustomFontFamily(
                    fontType = FontType.fromId(mainFontType),
                    robotoSettings = FontAxes.parseSettings(
                        robotoSettings,
                        FontAxes.ROBOTO_FLEX_AXES
                    ),
                    googleSansSettings = FontAxes.parseSettings(
                        googleSansSettings,
                        FontAxes.GOOGLE_SANS_AXES
                    )
                )
            }

            ScreenEnvironment(
                themePreference = themePref,
                coverTheme = applyCoverTheme,
                blackedOutModeEnabled = blackedOut,
                fontFamily = customFontFamily,
                mainFont = customMainFontFamily
            ) { layoutType, isLandscape ->

                CustomizationLayout(
                    onNavigateBack = { finish() },
                    viewModel = settingsViewModel,
                    layoutType = layoutType,
                    appSize = currentContainerSize
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        settingsViewModel.updateCurrentLanguage()

        settingsViewModel.refreshThemeState()
        // Usage access is granted on a system screen, so the state may have changed while away.
        settingsViewModel.refreshUsageAccess()
        // So is privileged access, and with it whether this device has the bubbles command at all.
        // The tile below is hidden while that probe says unsupported, so a stale answer hid the
        // Bubbles toggle permanently on a phone that does support it.
        settingsViewModel.refreshDeviceCapabilities()
        themePreferenceState = sharedPreferenceManager.theme
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize
    }
}
