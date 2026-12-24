package com.xenonware.launcher.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.xenon.mylibrary.theme.CoverTokens
import com.xenon.mylibrary.theme.DefaultCoverTokens
import com.xenon.mylibrary.theme.LayoutType
import com.xenon.mylibrary.theme.ProvideCoverMode
import com.xenon.mylibrary.theme.QuicksandTitleVariable
import com.xenon.mylibrary.theme.resolveLayoutType
import com.xenonware.launcher.util.LocalMainFontFamily
import com.xenonware.launcher.util.LocalSubFontFamily

@Composable
fun ScreenEnvironment(
    themePreference: Int,
    coverTheme: Boolean,
    blackedOutModeEnabled: Boolean,
    statusBarDarkIconsOverride: Boolean? = null,
    navigationBarDarkIconsOverride: Boolean? = null,
    fontFamily: FontFamily = FontFamily.Default,
    mainFont: FontFamily = QuicksandTitleVariable,
    coverTokens: CoverTokens = DefaultCoverTokens,
    content: @Composable (layoutType: LayoutType, isLandscape: Boolean) -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val useDynamicColor = true

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = this.maxWidth
        val screenHeight = this.maxHeight
        val dimensionForLayout = if (isLandscape) screenHeight else screenWidth

        val layoutType = resolveLayoutType(dimensionForLayout, coverTheme)
        val isCoverMode = layoutType == LayoutType.COVER

        val appIsDarkTheme = when {
            isCoverMode -> true
            else -> when (themePreference) {
                0 -> false
                1 -> true
                else -> isSystemInDarkTheme()
            }
        }

        CompositionLocalProvider(
            LocalMainFontFamily provides mainFont,
            LocalSubFontFamily provides fontFamily
        ) {
            XenonTheme(
                darkTheme = appIsDarkTheme,
                useBlackedOutDarkTheme = appIsDarkTheme && blackedOutModeEnabled,
                dynamicColor = useDynamicColor,
                isCoverMode = isCoverMode
            ) {
                @Suppress("DEPRECATION")
                val systemUiController = rememberSystemUiController()
                val view = LocalView.current

                val darkIconsForSystemBars = when {
                    isCoverMode -> false
                    statusBarDarkIconsOverride != null -> statusBarDarkIconsOverride
                    else -> !appIsDarkTheme
                }

                if (!view.isInEditMode) {
                    SideEffect {
                        systemUiController.setStatusBarColor(
                            color = Color.Transparent,
                            darkIcons = statusBarDarkIconsOverride ?: darkIconsForSystemBars
                        )
                        systemUiController.setNavigationBarColor(
                            color = Color.Transparent,
                            darkIcons = navigationBarDarkIconsOverride ?: darkIconsForSystemBars,
                            navigationBarContrastEnforced = false
                        )
                    }
                }
                ProvideCoverMode(isCoverMode = isCoverMode, coverTokens = coverTokens) {
                    content(layoutType, isLandscape)
                }
            }
        }
    }
}
