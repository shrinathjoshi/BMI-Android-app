package com.example.hp.bmi.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hp.bmi.AppContainer
import com.example.hp.bmi.ui.calculator.CalculatorScreen
import com.example.hp.bmi.ui.history.HistoryScreen
import com.example.hp.bmi.ui.history.HistoryViewModel
import com.example.hp.bmi.ui.registration.RegistrationScreen
import com.example.hp.bmi.ui.registration.RegistrationViewModel
import com.example.hp.bmi.ui.result.ResultScreen
import com.example.hp.bmi.ui.result.ResultViewModel

object Routes {
    const val REGISTRATION = "registration"
    const val CALCULATOR = "calculator"
    const val HISTORY = "history"
    const val RESULT = "result/{bmi}"

    fun result(bmi: Double): String = "result/${Uri.encode(bmi.toString())}"
}

@Composable
fun BmiNavHost(
    container: AppContainer,
    startDestination: String,
    onExit: () -> Unit,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.REGISTRATION) {
            val viewModel: RegistrationViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        RegistrationViewModel(container.profileRepository)
                    }
                },
            )
            RegistrationScreen(
                viewModel = viewModel,
                onRegistered = {
                    navController.navigate(Routes.CALCULATOR) {
                        popUpTo(Routes.REGISTRATION) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.CALCULATOR) {
            val profileName = remember {
                container.profileRepository.getProfile()?.name.orEmpty()
            }
            CalculatorScreen(
                profileName = profileName,
                onCalculate = { bmi ->
                    navController.navigate(Routes.result(bmi))
                },
                onHistory = {
                    navController.navigate(Routes.HISTORY)
                },
                onExit = onExit,
            )
        }

        composable(Routes.HISTORY) {
            val viewModel: HistoryViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        HistoryViewModel(container.bmiRepository)
                    }
                },
            )
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onCalculate = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.RESULT,
            arguments = listOf(
                navArgument("bmi") { type = NavType.StringType },
            ),
        ) {
            val viewModel: ResultViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        ResultViewModel(createSavedStateHandle(), container.bmiRepository)
                    }
                },
            )
            ResultScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
