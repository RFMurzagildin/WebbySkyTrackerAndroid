package ru.itis.webbyskytracker.ui.auth.forgot

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.itis.webbyskytracker.ui.auth.components.AuthScreen
import ru.itis.webbyskytracker.ui.auth.components.AuthTextField
import ru.itis.webbyskytracker.ui.auth.components.GradientButton
import ru.itis.webbyskytracker.ui.navigation.Screen

@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    viewModel: ForgotPasswordViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.sentEmail) {
        uiState.sentEmail?.let { email ->
            navController.navigate(Screen.ResetPassword.createRoute(email))
            viewModel.onNavigated()
        }
    }

    AuthScreen(onBack = { navController.popBackStack() }) {
        Text(
            "Введите свою почту",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )

        Spacer(modifier = Modifier.height(28.dp))

        AuthTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "Почта",
            keyboardType = KeyboardType.Email
        )

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(uiState.error!!, color = Color(0xFFE83A7E), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        GradientButton(
            text = "Готово",
            isLoading = uiState.isLoading,
            onClick = viewModel::sendResetCode
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}
