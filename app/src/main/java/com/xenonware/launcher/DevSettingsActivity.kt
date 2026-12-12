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
import com.xenonware.launcher.ui.layouts.dev_settings.DevSettingsLayout
import com.xenonware.launcher.util.FontAxes
import com.xenonware.launcher.util.FontType
import com.xenonware.launcher.ui.theme.ScreenEnvironment
import com.xenonware.launcher.util.createCustomFontFamily
import com.xenonware.launcher.viewmodel.DevSettingsViewModel
import com.xenonware.launcher.viewmodel.SettingsViewModel

class DevSettingsActivity : ComponentActivity() {

    private lateinit var devSettingsViewModel: DevSettingsViewModel
    private lateinit var mainSettingsViewModel: SettingsViewModel
    private lateinit var sharedPreferenceManager: SharedPreferenceManager

    private var themePreferenceState by mutableIntStateOf(0)
    private var blackedOutModeState by mutableStateOf(false)
    private var coverThemeEnabledState by mutableStateOf(false)
    private var coverDisplaySizeState by mutableStateOf(IntSize.Zero)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        mainSettingsViewModel = ViewModelProvider(
            this,
            SettingsViewModel.SettingsViewModelFactory(application)
        )[SettingsViewModel::class.java]

        devSettingsViewModel = ViewModelProvider(this)[DevSettingsViewModel::class.java]
        sharedPreferenceManager = SharedPreferenceManager(applicationContext)

        themePreferenceState = sharedPreferenceManager.theme
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize

        setContent {
            val currentContainerSize = LocalWindowInfo.current.containerSize

            val vmThemePref by mainSettingsViewModel.currentThemeIndex.collectAsState()
            val vmBlackedOut by mainSettingsViewModel.blackedOutModeEnabled.collectAsState()
            val vmCoverThemeEnabled by mainSettingsViewModel.enableCoverTheme.collectAsState()
            val vmCoverDisplaySize by mainSettingsViewModel.coverDisplaySize.collectAsState()

            LaunchedEffect(vmThemePref) { themePreferenceState = vmThemePref }
            LaunchedEffect(vmBlackedOut) { blackedOutModeState = vmBlackedOut }
            LaunchedEffect(vmCoverThemeEnabled) { coverThemeEnabledState = vmCoverThemeEnabled }
            LaunchedEffect(vmCoverDisplaySize) { coverDisplaySizeState = vmCoverDisplaySize }

            val themePref = themePreferenceState
            val blackedOut = blackedOutModeState
            val coverThemeEnabled = coverThemeEnabledState
            val coverDisplaySize = coverDisplaySizeState

            val applyCoverTheme = remember(currentContainerSize, coverThemeEnabled, coverDisplaySize) {
                mainSettingsViewModel.applyCoverTheme(currentContainerSize)
            }

            val fontType by mainSettingsViewModel.fontType.collectAsState()
            val mainFontType by mainSettingsViewModel.mainFontType.collectAsState()
            val robotoSettings by mainSettingsViewModel.robotoFlexSettings.collectAsState()
            val googleSansSettings by mainSettingsViewModel.googleSansFlexSettings.collectAsState()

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
                DevSettingsLayout(
                    onNavigateBack = { finish() },
                    viewModel = devSettingsViewModel,
                    isLandscape = isLandscape,
                    layoutType = layoutType,
                    appSize = currentContainerSize
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        devSettingsViewModel.updateCrashLogStatus()

        mainSettingsViewModel.refreshThemeState()
        themePreferenceState = sharedPreferenceManager.theme
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize
    }
}
