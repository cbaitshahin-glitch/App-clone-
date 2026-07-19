package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ui.screens.appdetail.AppDetailScreen
import com.example.ui.screens.applist.AppListScreen
import com.example.ui.screens.dashboard.HomeDashboardScreen
import com.example.ui.screens.sandbox.SandboxScreen
import com.example.ui.screens.sandbox.SandboxWebViewScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.tools.PermissionScreen
import com.example.ui.screens.tools.StorageAnalyzerScreen
import com.example.ui.screens.tools.ToolsScreen
import com.example.ui.viewmodel.DualAppsViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: DualAppsViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
        modifier = modifier
    ) {
        composable(Routes.DASHBOARD) {
            HomeDashboardScreen(
                viewModel = viewModel,
                onNavigateToAppList = { navController.navigate(Routes.APP_LIST) },
                onNavigateToAppDetail = { pkg -> navController.navigate(Routes.appDetailsRoute(pkg)) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.APP_LIST) {
            AppListScreen(
                viewModel = viewModel,
                onNavigateToAppDetail = { pkg -> navController.navigate(Routes.appDetailsRoute(pkg)) }
            )
        }

        composable(
            route = Routes.APP_DETAILS,
            arguments = listOf(navArgument("packageName") { type = NavType.StringType })
        ) { backStackEntry ->
            val packageName = backStackEntry.arguments?.getString("packageName") ?: ""
            AppDetailScreen(
                packageName = packageName,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SANDBOX) {
            SandboxScreen(
                viewModel = viewModel,
                onNavigateToWebview = { id -> navController.navigate(Routes.sandboxWebviewRoute(id)) }
            )
        }

        composable(
            route = Routes.SANDBOX_WEBVIEW,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val configId = backStackEntry.arguments?.getInt("id") ?: 0
            SandboxWebViewScreen(
                configId = configId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TOOLS) {
            ToolsScreen(
                viewModel = viewModel,
                onNavigateToStorage = { navController.navigate(Routes.STORAGE_ANALYZER) },
                onNavigateToPermissions = { navController.navigate(Routes.PERMISSIONS) }
            )
        }

        composable(Routes.PERMISSIONS) {
            PermissionScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAppDetail = { pkg -> navController.navigate(Routes.appDetailsRoute(pkg)) }
            )
        }

        composable(Routes.STORAGE_ANALYZER) {
            StorageAnalyzerScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAppDetail = { pkg -> navController.navigate(Routes.appDetailsRoute(pkg)) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
