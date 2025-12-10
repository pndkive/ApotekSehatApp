package com.example.apoteksehatapp.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.apoteksehatapp.data.Medicine
import com.example.apoteksehatapp.data.SupabaseClient
import com.example.apoteksehatapp.viewmodel.MedicineViewModel
import io.github.jan.supabase.gotrue.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScreen(
    viewModel: MedicineViewModel = viewModel(),
    onLogout: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.getMedicines() }

    var currentTab by remember { mutableStateOf(0) }
    val currentUserEmail = SupabaseClient.client.auth.currentUserOrNull()?.email ?: "Admin"

    var searchQuery by remember { mutableStateOf("") }
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }

    var showFormDialog by remember { mutableStateOf(false) }
    var showDetailDialog by remember { mutableStateOf(false) }
    var selectedMedicine by remember { mutableStateOf<Medicine?>(null) }

    val context = LocalContext.current

    val filteredList = viewModel.medicineList.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            if (currentTab == 0) {
                if (isSelectionMode) {
                    TopAppBar(
                        title = { Text("${selectedIds.size} Dipilih") },
                        navigationIcon = {
                            IconButton(onClick = {
                                isSelectionMode = false
                                selectedIds = emptySet()
                            }) {
                                Icon(Icons.Default.Close, "Batal")
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                selectedIds = if (selectedIds.size == filteredList.size) emptySet() else filteredList.mapNotNull { it.id }.toSet()
                            }) {
                                Icon(Icons.Default.CheckCircle, "Pilih Semua")
                            }
                            IconButton(onClick = {
                                if (selectedIds.isNotEmpty()) {
                                    viewModel.deleteMultipleMedicines(selectedIds.toList())
                                    isSelectionMode = false
                                    selectedIds = emptySet()
                                }
                            }) {
                                Icon(Icons.Default.Delete, "Hapus", tint = Color.Red)
                            }
                        }
                    )
                } else {
                    Column {
                        TopAppBar(
                            title = { Text("Admin Apotek") },
                            actions = {
                                IconButton(onClick = { isSelectionMode = true }) {
                                    Icon(Icons.Default.Edit, "Mode Edit")
                                }
                            }
                        )
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            placeholder = { Text("Cari obat (misal: Bodrex)...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Obat") },
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profil") },
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 }
                )
            }
        },
        floatingActionButton = {
            if (currentTab == 0 && !isSelectionMode) {
                FloatingActionButton(onClick = {
                    selectedMedicine = null
                    showFormDialog = true
                }) {
                    Icon(Icons.Default.Add, "Tambah Obat")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (currentTab == 0) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (filteredList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (searchQuery.isEmpty()) "Belum ada obat." else "Obat tidak ditemukan.")
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredList) { obat ->
                                MedicineCardv2(
                                    obat = obat,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedIds.contains(obat.id),
                                    onClick = {
                                        if (isSelectionMode) {
                                            val currentIds = selectedIds.toMutableSet()
                                            if (currentIds.contains(obat.id)) currentIds.remove(obat.id) else currentIds.add(obat.id!!)
                                            selectedIds = currentIds
                                        } else {
                                            selectedMedicine = obat
                                            showDetailDialog = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                ProfileScreen(email = currentUserEmail, onLogout = onLogout)
            }
        }

        if (showDetailDialog && selectedMedicine != null) {
            MedicineDetailDialog(
                medicine = selectedMedicine!!,
                onDismiss = { showDetailDialog = false },
                onEditClick = {
                    showDetailDialog = false
                    showFormDialog = true
                }
            )
        }

        if (showFormDialog) {
            MedicineFormDialog(
                medicine = selectedMedicine,
                onDismiss = { showFormDialog = false },
                onConfirm = { name, price, desc, imageUri ->
                    val imageBytes = if (imageUri != null) context.contentResolver.openInputStream(imageUri)?.readBytes() else null

                    if (selectedMedicine == null) {
                        if (imageBytes != null) {
                            viewModel.addMedicine(name, price, desc, imageBytes)
                            showFormDialog = false
                            viewModel.getMedicines()
                        }
                    } else {
                        viewModel.updateMedicine(selectedMedicine!!.id!!, name, price, desc, imageBytes, selectedMedicine!!.image_url)
                        showFormDialog = false
                        viewModel.getMedicines()
                    }
                },
                onDelete = {
                    if (selectedMedicine != null) {
                        viewModel.deleteMedicine(selectedMedicine!!.id!!)
                        showFormDialog = false
                        viewModel.getMedicines()
                    }
                }
            )
        }
    }
}

@Composable
fun MedicineCardv2(
    obat: Medicine,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier
            .clickable { onClick() }
            .then(
                if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)) else Modifier
            )
    ) {
        Box {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = obat.image_url,
                    contentDescription = obat.name,
                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = obat.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = "Rp ${obat.price}", color = MaterialTheme.colorScheme.primary)
            }

            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = null,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
fun MedicineDetailDialog(
    medicine: Medicine,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit
) {
    var showFullImage by remember { mutableStateOf(false) }

    if (showFullImage) {
        FullImageDialog(imageUrl = medicine.image_url, onDismiss = { showFullImage = false })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(medicine.name, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showFullImage = true }
                ) {
                    AsyncImage(
                        model = medicine.image_url,
                        contentDescription = "Klik untuk perbesar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Text(
                        text = "Klik untuk perbesar",
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .fillMaxWidth()
                            .padding(4.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Harga:", fontSize = 14.sp, color = Color.Gray)
                Text("Rp ${medicine.price}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Deskripsi:", fontSize = 14.sp, color = Color.Gray)
                Text(text = medicine.description ?: "Tidak ada deskripsi.", fontSize = 16.sp)
            }
        },
        confirmButton = {
            Button(onClick = onEditClick) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
fun MedicineFormDialog(
    medicine: Medicine?,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, String, Uri?) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember { mutableStateOf(medicine?.name ?: "") }
    var priceStr by remember { mutableStateOf(medicine?.price?.toString() ?: "") }
    var desc by remember { mutableStateOf(medicine?.description ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> selectedImageUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (medicine == null) "Tambah Obat" else "Edit Data") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(model = selectedImageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else if (medicine != null) {
                        AsyncImage(model = medicine.image_url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                    Button(
                        onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                    ) {
                        Text(if (medicine == null) "Pilih Gambar" else "Ganti Gambar")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Obat") })
                OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Harga") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Deskripsi") }, minLines = 3)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotEmpty() && priceStr.isNotEmpty()) {
                    onConfirm(name, priceStr.toLong(), desc, selectedImageUri)
                }
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            Row {
                if (medicine != null) {
                    TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text("Hapus")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        }
    )
}

@Composable
fun FullImageDialog(imageUrl: String, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false) // Biar Full Layar
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
        }
    }
}