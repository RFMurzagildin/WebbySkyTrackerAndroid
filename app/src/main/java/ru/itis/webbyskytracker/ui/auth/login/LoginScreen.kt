package ru.itis.webbyskytracker.ui.auth.login

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.itis.webbyskytracker.ui.auth.components.AuthScreen
import ru.itis.webbyskytracker.ui.auth.components.AuthTextField
import ru.itis.webbyskytracker.ui.auth.components.GradientButton
import ru.itis.webbyskytracker.ui.navigation.Screen

@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigateToHome) {
        if (uiState.navigateToHome) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
            viewModel.onNavigated()
        }
    }

    AuthScreen {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Привет!", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            Text("Войди в свой аккаунт", fontSize = 15.sp, color = Color(0xFF9E9E9E))
        }

        Spacer(modifier = Modifier.height(28.dp))

        AuthTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "Почта",
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = "Пароль",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = { navController.navigate(Screen.ForgotPassword.route) }) {
                Text("Забыл свой пароль?", color = Color(0xFFAAAAAA), fontSize = 14.sp)
            }
        }

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(uiState.error!!, color = Color(0xFFE83A7E), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        GradientButton(text = "Войти", isLoading = uiState.isLoading, onClick = viewModel::login)

        Spacer(modifier = Modifier.weight(1f))

        TextButton(
            onClick = { navController.navigate(Screen.Register.route) },
            modifier = Modifier.padding(bottom = 20.dp)
        ) {
            Text(
                buildAnnotatedString {
                    append("У тебя нет аккаунта? ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))) {
                        append("Создать")
                    }
                },
                color = Color(0xFF9E9E9E),
                fontSize = 15.sp
            )
        }
    }
}
