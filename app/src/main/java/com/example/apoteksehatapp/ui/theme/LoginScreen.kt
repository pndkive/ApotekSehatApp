package com.example.apoteksehatapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apoteksehatapp.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    var isLoginMode by remember { mutableStateOf(true) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(viewModel.isLoginSuccess) {
        if (viewModel.isLoginSuccess) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isLoginMode) "Login Apotek" else "Buat Akun Baru",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.message != null) {
            val msg = viewModel.message!!
            val msgColor = if (msg.contains("Berhasil", ignoreCase = true)) Color(0xFF4CAF50) else Color.Red

            Text(text = msg, color = msgColor)
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (viewModel.isLoading) {
            CircularProgressIndicator()
        } else {
            if (isLoginMode) {
                val context = androidx.compose.ui.platform.LocalContext.current
                Button(
                    onClick = {viewModel.login(context, email, password)},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("MASUK")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Belum punya akun?")
                    TextButton(onClick = {
                        isLoginMode = false
                        viewModel.message = null
                    }) {
                        Text("Daftar disini")
                    }
                }

            } else {
                Button(
                    onClick = { viewModel.register(email, password) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("DAFTAR")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sudah punya akun?")
                    TextButton(onClick = {
                        isLoginMode = true
                        viewModel.message = null
                    }) {
                        Text("Masuk disini")
                    }
                }
            }
        }
    }
}