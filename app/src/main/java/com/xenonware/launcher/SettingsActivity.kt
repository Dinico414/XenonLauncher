package com.xenonware.launcher

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest.Builder
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.core.view.WindowCompat.setDecorFitsSystemWindows
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.identity.Identity.getSignInClient
import com.xenonware.launcher.data.SharedPreferenceManager
import com.xenonware.launcher.presentation.sign_in.GoogleAuthUiClient
import com.xenonware.launcher.presentation.sign_in.SignInViewModel
import com.xenonware.launcher.presentation.sign_in.SignInViewModel.SignInViewModelFactory
import com.xenonware.launcher.ui.layouts.settings.Settings
import com.xenonware.launcher.ui.theme.ScreenEnvironment
import com.xenonware.launcher.util.FontAxes
import com.xenonware.launcher.util.FontType
import com.xenonware.launcher.util.createCustomFontFamily
import com.xenonware.launcher.viewmodel.SettingsViewModel
import com.xenonware.launcher.viewmodel.SettingsViewModel.SettingsViewModelFactory
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {

    private val sharedPreferenceManager by lazy { SharedPreferenceManager(application) }

    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var signInViewModel: SignInViewModel

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(
            context = applicationContext,
            oneTapClient = getSignInClient(applicationContext)
        )
    }

    private var themePreferenceState by mutableIntStateOf(0)
    private var blackedOutModeState by mutableStateOf(false)
    private var coverThemeEnabledState by mutableStateOf(false)
    private var coverDisplaySizeState by mutableStateOf(IntSize.Zero)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        settingsViewModel = ViewModelProvider(
            this,
            SettingsViewModelFactory(application)
        )[SettingsViewModel::class.java]

        signInViewModel = ViewModelProvider(
            this,
            SignInViewModelFactory(application)
        )[SignInViewModel::class.java]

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

                val context = LocalContext.current
                val state by signInViewModel.state.collectAsStateWithLifecycle()

                val oneTapLauncher = rememberLauncherForActivityResult(
                    contract = StartIntentSenderForResult(),
                    onResult = { result ->
                        if (result.resultCode == RESULT_OK) {
                            lifecycleScope.launch {
                                val signInResult = googleAuthUiClient.signInWithIntent(
                                    intent = result.data ?: return@launch
                                )
                                signInViewModel.onSignInResult(signInResult)
                            }
                        }
                    }
                )

                val traditionalSignInLauncher = rememberLauncherForActivityResult(
                    contract = StartActivityForResult(),
                    onResult = { result ->
                        if (result.resultCode == RESULT_OK) {
                            lifecycleScope.launch {
                                val signInResult = googleAuthUiClient.signInWithTraditionalIntent(
                                    intent = result.data ?: return@launch
                                )
                                signInViewModel.onSignInResult(signInResult)
                            }
                        }
                    }
                )

                Settings(
                    onNavigateBack = { finish() },
                    viewModel = settingsViewModel,
                    onNavigateToDeveloperOptions = {
                        val intent = Intent(context, DevSettingsActivity::class.java)
                        context.startActivity(intent)
                    },
                    state = state,
                    googleAuthUiClient = googleAuthUiClient,
                    onSignInClick = {
                        lifecycleScope.launch {
                            val signInResult = googleAuthUiClient.signIn()
                            if (signInResult != null) {
                                oneTapLauncher.launch(Builder(signInResult.pendingIntent.intentSender).build())
                            } else {
                                traditionalSignInLauncher.launch(googleAuthUiClient.getTraditionalSignInIntent())
                            }
                        }
                    },
                    onSignOutClick = {
                        settingsViewModel.onSignOutClicked()
                    },
                    onConfirmSignOut = {
                        lifecycleScope.launch {
                            googleAuthUiClient.signOut()
                            
                            sharedPreferenceManager.isUserLoggedIn = false
                            settingsViewModel.dismissSignOutDialog()
                            signInViewModel.resetState()
                            
                            val intent = packageManager.getLaunchIntentForPackage(packageName)
                            if (intent != null) {
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                startActivity(intent)
                                finish()
                            }
                        }
                    },
                    appSize = currentContainerSize
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        settingsViewModel.updateCurrentLanguage()
        settingsViewModel.refreshDeveloperModeState()
        settingsViewModel.refreshPermissions()
        // Privileged access and the bubbles command can change while this screen is not shown.
        settingsViewModel.refreshDeviceCapabilities()
        lifecycleScope.launch {
            val user = googleAuthUiClient.getSignedInUser()
            sharedPreferenceManager.isUserLoggedIn = user != null
            signInViewModel.updateSignInState(user)
        }

        settingsViewModel.refreshThemeState()
        if (!settingsViewModel.showThemeDialog.value) {
            themePreferenceState = sharedPreferenceManager.theme
        }
        blackedOutModeState = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState = sharedPreferenceManager.coverThemeEnabled
        coverDisplaySizeState = sharedPreferenceManager.coverDisplaySize
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ContextWrapper(newBase))
    }
}
