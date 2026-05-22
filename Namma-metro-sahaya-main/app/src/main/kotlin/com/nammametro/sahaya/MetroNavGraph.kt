package com.nammametro.sahaya

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nammametro.sahaya.core.util.Routes
import com.nammametro.sahaya.ui.exit.ExitFinderScreen
import com.nammametro.sahaya.ui.fare.FareSummaryScreen
import com.nammametro.sahaya.ui.guide.VisualGuideScreen
import com.nammametro.sahaya.ui.home.HomeScreen
import com.nammametro.sahaya.ui.interchange.InterchangeScreen
import com.nammametro.sahaya.ui.settings.SettingsScreen

@Composable
fun MetroNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToFare = { from, to -> navController.navigate(Routes.fareSummary(from, to)) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(
            Routes.FARE_SUMMARY,
            arguments = listOf(navArgument("fromId") { type = NavType.StringType }, navArgument("toId") { type = NavType.StringType })
        ) {
            FareSummaryScreen(
                onStartJourney = { from, to -> navController.navigate(Routes.visualGuide(from, to)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.VISUAL_GUIDE,
            arguments = listOf(navArgument("fromId") { type = NavType.StringType }, navArgument("toId") { type = NavType.StringType })
        ) {
            VisualGuideScreen(
                onInterchange = { stationId -> navController.navigate(Routes.interchange(stationId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.INTERCHANGE,
            arguments = listOf(navArgument("stationId") { type = NavType.StringType })
        ) {
            InterchangeScreen(
                stationId = it.arguments?.getString("stationId") ?: "",
                onContinue = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.EXIT_FINDER,
            arguments = listOf(navArgument("stationId") { type = NavType.StringType })
        ) {
            ExitFinderScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
