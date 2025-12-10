package com.example.apoteksehatapp.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apoteksehatapp.data.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)
    var isLoginSuccess by mutableStateOf(false)
    var userEmail by mutableStateOf<String?>(null)

    fun checkSession(context: Context) {
        val pref = context.getSharedPreferences("session_data", Context.MODE_PRIVATE)
        val isLoggedIn = pref.getBoolean("is_logged_in", false)

        if (isLoggedIn) {
            val currentUser = SupabaseClient.client.auth.currentUserOrNull()
            if (currentUser != null) {
                userEmail = currentUser.email
                isLoginSuccess = true
            }
        }
    }

    fun login(context: Context, emailInput: String, passwordInput: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                message = null

                SupabaseClient.client.auth.signInWith(Email) {
                    email = emailInput
                    password = passwordInput
                }

                val pref = context.getSharedPreferences("session_data", Context.MODE_PRIVATE)
                pref.edit().putBoolean("is_logged_in", true).apply()

                userEmail = emailInput
                isLoginSuccess = true

            } catch (e: Exception) {
                message = "Login Gagal: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun register(emailInput: String, passwordInput: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                message = null
                SupabaseClient.client.auth.signUpWith(Email) {
                    email = emailInput
                    password = passwordInput
                }
                message = "Register Berhasil! Silakan Login."
            } catch (e: Exception) {
                message = "Register Gagal: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun logout(context: Context) {
        viewModelScope.launch {
            SupabaseClient.client.auth.signOut()

            val pref = context.getSharedPreferences("session_data", Context.MODE_PRIVATE)
            pref.edit().clear().apply()

            userEmail = null
            isLoginSuccess = false
        }
    }
}