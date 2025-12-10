package com.example.apoteksehatapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerScreen(
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Apotek Sehat (Pembeli)") })
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Halaman Khusus Pembeli")
            Text("(Fitur Keranjang & Checkout disini)")

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = onLogout) {
                Text("Logout Pembeli")
            }
        }
    }
}