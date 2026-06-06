package ru.itis.webbyskytracker.ui.auth.register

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
fun RegisterScreen(navController: NavController, viewModel: RegisterViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.registeredEmail) {
        uiState.registeredEmail?.let { email ->
            navController.navigate(Screen.VerifyEmail.createRoute(email))
            viewModel.onNavigated()
        }
    }

    AuthScreen {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Привет!", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            Text("Создай новый аккаунт", fontSize = 15.sp, color = Color(0xFF9E9E9E))
        }

        Spacer(modifier = Modifier.height(22.dp))

        AuthTextField(
            value = uiState.username,
            onValueChange = viewModel::onUsernameChange,
            placeholder = "Никнейм"
        )
        Spacer(modifier = Modifier.height(10.dp))
        AuthTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "Почта",
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(10.dp))
        AuthTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = "Пароль",
            isPassword = true
        )
        Spacer(modifier = Modifier.height(10.dp))
        AuthTextField(
            value = uiState.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            placeholder = "Повторный пароль",
            isPassword = true
        )

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(uiState.error!!, color = Color(0xFFE83A7E), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        GradientButton(text = "Создать", isLoading = uiState.isLoading, onClick = viewModel::register)

        Spacer(modifier = Modifier.weight(1f))

        TextButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.padding(bottom = 20.dp)
        ) {
            Text(
                buildAnnotatedString {
                    append("У тебя уже есть аккаунт? ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))) {
                        append("Войти")
                    }
                },
                color = Color(0xFF9E9E9E),
                fontSize = 15.sp
            )
        }
    }
}
