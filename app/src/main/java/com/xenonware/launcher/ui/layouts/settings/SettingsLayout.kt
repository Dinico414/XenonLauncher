package com.xenonware.launcher.ui.layouts.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import com.xenon.mylibrary.theme.LayoutType
import com.xenonware.launcher.presentation.sign_in.SignInState
import com.xenonware.launcher.viewmodel.SettingsViewModel

@Composable
fun SettingsLayout(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel,
    isLandscape: Boolean,
    layoutType: LayoutType,
    onNavigateToDeveloperOptions: () -> Unit,
    modifier: Modifier = Modifier,
    state: SignInState,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onConfirmSignOut: () -> Unit,
    appSize: IntSize,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Settings(
            onNavigateBack = onNavigateBack,
            viewModel = viewModel,
            onNavigateToDeveloperOptions = onNavigateToDeveloperOptions,
            state = state,
            onSignInClick = onSignInClick,
            onSignOutClick = onSignOutClick,
            onConfirmSignOut = onConfirmSignOut,
            layoutType = layoutType,
            isLandscape = isLandscape,
            appSize = appSize
        )
    }
}
