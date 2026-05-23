package com.example.moutia_presapp.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "customer" // customer or provider
)
