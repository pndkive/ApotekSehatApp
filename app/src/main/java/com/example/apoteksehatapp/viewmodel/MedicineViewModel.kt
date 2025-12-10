package com.example.apoteksehatapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apoteksehatapp.data.Medicine
import com.example.apoteksehatapp.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch

class MedicineViewModel : ViewModel() {
    var medicineList = mutableStateListOf<Medicine>()
    fun getMedicines() {
        viewModelScope.launch {
            try {
                val result = SupabaseClient.client.from("medicines")
                    .select {
                        order("id", Order.DESCENDING)
                    }.decodeList<Medicine>()

                medicineList.clear()
                medicineList.addAll(result)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addMedicine(name: String, price: Long, desc: String, imageBytes: ByteArray) {
        viewModelScope.launch {
            try {
                val imageUrl = uploadImage(imageBytes)
                val newMed = Medicine(name = name, price = price, description = desc, image_url = imageUrl)
                SupabaseClient.client.from("medicines").insert(newMed)
                getMedicines()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateMedicine(id: Long, name: String, price: Long, desc: String, imageBytes: ByteArray?, oldImageUrl: String) {
        viewModelScope.launch {
            try {
                val finalImageUrl = if (imageBytes != null) uploadImage(imageBytes) else oldImageUrl

                val updatedMed = Medicine(id = id, name = name, price = price, description = desc, image_url = finalImageUrl)

                SupabaseClient.client.from("medicines").update(updatedMed) {
                    filter { eq("id", id) }
                }
                getMedicines()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteMedicine(id: Long) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("medicines").delete {
                    filter { eq("id", id) }
                }
                getMedicines()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun uploadImage(bytes: ByteArray): String {
        val fileName = "obat_${System.currentTimeMillis()}.jpg"
        val bucket = SupabaseClient.client.storage.from("apotek-images")
        bucket.upload(fileName, bytes)
        return bucket.publicUrl(fileName)
    }

    fun deleteMultipleMedicines(ids: List<Long>) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("medicines").delete {
                    filter {
                        isIn("id", ids)
                    }
                }
                getMedicines()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}