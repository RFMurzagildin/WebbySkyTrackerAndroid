package ru.itis.webbyskytracker.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.itis.webbyskytracker.data.storage.TokenStorage
import ru.itis.webbyskytracker.ui.auth.forgot.ForgotPasswordScreen
import ru.itis.webbyskytracker.ui.auth.login.LoginScreen
import ru.itis.webbyskytracker.ui.auth.register.RegisterScreen
import ru.itis.webbyskytracker.ui.auth.reset.ResetPasswordScreen
import ru.itis.webbyskytracker.ui.auth.verify.VerifyEmailScreen
import ru.itis.webbyskytracker.ui.habits.HabitDetailScreen
import ru.itis.webbyskytracker.ui.home.HomeScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object VerifyEmail : Screen("verify_email/{email}") {
        fun createRoute(email: String) = "verify_email/${Uri.encode(email)}"
    }
    object ForgotPassword : Screen("forgot_password")
    object ResetPassword : Screen("reset_password/{email}") {
        fun createRoute(email: String) = "reset_password/${Uri.encode(email)}"
    }
    object Home : Screen("home")
    object HabitDetail : Screen("habit_detail/{habitId}") {
        fun createRoute(habitId: Long) = "habit_detail/$habitId"
    }
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val startDestination = if (TokenStorage.accessToken != null) Screen.Home.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(
            route = Screen.VerifyEmail.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            VerifyEmailScreen(
                navController = navController,
                email = backStackEntry.arguments?.getString("email") ?: ""
            )
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController)
        }
        composable(
            route = Screen.ResetPassword.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            ResetPasswordScreen(
                navController = navController,
                email = backStackEntry.arguments?.getString("email") ?: ""
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(
            route = Screen.HabitDetail.route,
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: return@composable
            HabitDetailScreen(navController = navController, habitId = habitId)
        }
    }
}
