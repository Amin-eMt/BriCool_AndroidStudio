package com.example.moutia_presapp.data.model

data class ServiceProvider(
    val id: String = "",
    val name: String = "",
    val serviceType: String = "", // e.g., Plumber, Electrician
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val phone: String = ""
)
