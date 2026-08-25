package com.jo.autoclicker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jo.autoclicker.ui.screen.exportimport.ExportImportScreen
import com.jo.autoclicker.ui.screen.exportimport.ExportImportViewModel
import com.jo.autoclicker.ui.screen.home.HomeScreen
import com.jo.autoclicker.ui.screen.home.HomeViewModel
import com.jo.autoclicker.ui.screen.onboarding.AccessibilityDisclosureScreen
import com.jo.autoclicker.ui.screen.onboarding.LanguageSelectionScreen
import com.jo.autoclicker.ui.screen.onboarding.OverlayDisclosureScreen
import com.jo.autoclicker.ui.screen.onboarding.SafetyGuideScreen
import com.jo.autoclicker.ui.screen.onboarding.WelcomeScreen
import com.jo.autoclicker.ui.screen.permissions.PermissionGuideScreen
import com.jo.autoclicker.ui.screen.privacy.PrivacyPolicyScreen
import com.jo.autoclicker.ui.screen.profiles.ProfileListScreen
import com.jo.autoclicker.ui.screen.profiles.ProfileListViewModel
import com.jo.autoclicker.ui.screen.settings.SettingsScreen
import com.jo.autoclicker.ui.screen.settings.SettingsViewModel
import com.jo.autoclicker.ui.screen.targets.TargetManagementScreen
import com.jo.autoclicker.ui.screen.targets.TargetManagementViewModel
import com.jo.autoclicker.ui.screen.volumelock.VolumeLockScreen
import com.jo.autoclicker.ui.screen.volumelock.VolumeLockViewModel

@Composable
fun AppNavigation(
    startDestination: String,
    currentLanguageCode: String,
    onLanguageSelected: (String) -> Unit,
    onCompleteOnboarding: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable("language_select") {
            LanguageSelectionScreen(
                currentLanguageCode = currentLanguageCode,
                onLanguageSelected = { languageCode ->
                    onLanguageSelected(languageCode)
                    navController.navigate("welcome") {
                        popUpTo("language_select") { inclusive = true }
                    }
                }
            )
        }
        composable("welcome") {
            WelcomeScreen(onNavigateNext = { navController.navigate("accessibility_disclosure") })
        }
        composable("accessibility_disclosure") {
            AccessibilityDisclosureScreen(onAcceptAndContinue = { navController.navigate("overlay_disclosure") })
        }
        composable("overlay_disclosure") {
            OverlayDisclosureScreen(onAcceptAndContinue = { navController.navigate("safety_guide") })
        }
        composable("safety_guide") {
            SafetyGuideScreen(onCompleteOnboarding = {
                onCompleteOnboarding()
                navController.navigate("home") {
                    popUpTo("welcome") { inclusive = true }
                }
            })
        }
        composable("home") {
            val homeViewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToProfiles = { navController.navigate("profiles") },
                onNavigateToVolumeLock = { navController.navigate("volume_lock") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToTargetManagement = { navController.navigate("targets") },
                onNavigateToPermissionGuide = { navController.navigate("permissions_guide") }
            )
        }
        composable("permissions_guide") {
            PermissionGuideScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("profiles") {
            val profileListViewModel: ProfileListViewModel = hiltViewModel()
            ProfileListScreen(
                viewModel = profileListViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("targets") {
            val targetsViewModel: TargetManagementViewModel = hiltViewModel()
            TargetManagementScreen(
                viewModel = targetsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("volume_lock") {
            val volumeLockViewModel: VolumeLockViewModel = hiltViewModel()
            VolumeLockScreen(
                viewModel = volumeLockViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = settingsViewModel,
                currentLanguageCode = currentLanguageCode,
                onLanguageSelected = onLanguageSelected,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPrivacy = { navController.navigate("privacy") },
                onNavigateToExportImport = { navController.navigate("export_import") }
            )
        }
        composable("export_import") {
            val exportImportViewModel: ExportImportViewModel = hiltViewModel()
            ExportImportScreen(
                viewModel = exportImportViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("privacy") {
            PrivacyPolicyScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
