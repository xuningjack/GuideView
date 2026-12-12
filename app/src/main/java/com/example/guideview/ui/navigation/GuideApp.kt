package com.example.guideview.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.guideview.ui.guide.GuideScreen
import com.example.guideview.ui.guide.GuideViewModel
import com.example.guideview.ui.guide.StartRoute
import com.example.guideview.ui.login.LoginScreen

object GuideRoute {
    const val Guide = "guide"
    const val Login = "login"
}

@Composable
fun GuideApp(viewModel: GuideViewModel = viewModel()) {
    val startRoute by viewModel.startRoute.collectAsStateWithLifecycle()
    when (startRoute) {
        StartRoute.Pending -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
        )
        StartRoute.Guide -> GuideNavHost(
            startDestination = GuideRoute.Guide,
            onGuideCompleted = viewModel::completeGuide,
        )
        StartRoute.Login -> GuideNavHost(
            startDestination = GuideRoute.Login,
            onGuideCompleted = viewModel::completeGuide,
        )
    }
}

@Composable
private fun GuideNavHost(
    startDestination: String,
    onGuideCompleted: (() -> Unit) -> Unit,
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(tween(durationMillis = 300)) },
        exitTransition = { fadeOut(tween(durationMillis = 200)) },
    ) {
        composable(GuideRoute.Guide) {
            GuideScreen(
                onEnter = {
                    onGuideCompleted {
                        navController.navigate(GuideRoute.Login) {
                            popUpTo(GuideRoute.Guide) { inclusive = true }
                        }
                    }
                },
            )
        }
        composable(GuideRoute.Login) {
            LoginScreen()
        }
    }
}
