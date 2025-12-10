package com.example.apoteksehatapp.data

import kotlinx.serialization.Serializable

@Serializable
data class Medicine(
    val id: Long? = null,
    val name: String,
    val price: Long,
    val description: String? = null,
    val image_url: String
)