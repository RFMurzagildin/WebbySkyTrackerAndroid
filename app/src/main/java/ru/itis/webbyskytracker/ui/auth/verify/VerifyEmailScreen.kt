package ru.itis.webbyskytracker.ui.auth.verify

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.itis.webbyskytracker.ui.auth.components.AuthScreen
import ru.itis.webbyskytracker.ui.auth.components.AuthTextField
import ru.itis.webbyskytracker.ui.auth.components.GradientButton
import ru.itis.webbyskytracker.ui.navigation.Screen

@Composable
fun VerifyEmailScreen(
    navController: NavController,
    email: String,
    viewModel: VerifyEmailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
            viewModel.onNavigated()
        }
    }

    AuthScreen(onBack = { navController.popBackStack() }) {
        Text("Подтвердите почту", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            "Мы отправили вам 5-значный код на адрес $email. Скопируйте его в поле ниже",
            fontSize = 14.sp,
            color = Color(0xFF9E9E9E),
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        AuthTextField(
            value = uiState.code,
            onValueChange = viewModel::onCodeChange,
            placeholder = "Код"
        )

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(uiState.error!!, color = Color(0xFFE83A7E), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        GradientButton(
            text = "Готово",
            isLoading = uiState.isLoading,
            onClick = { viewModel.verifyEmail(email) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { }) {
            Text("Отправить код повторно", color = Color(0xFF9E9E9E), fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}
