package com.example.bricool.data.model

data class ServiceProvider(
    val id: String = "",
    val name: String = "",
    val serviceType: String = "",
    val description: String = "",
    val address: String = "",
    val city: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val phone: String = "",
    val imageUrl: String = ""
) {
    val formattedRating: String
        get() = "%.1f".format(rating)

    val starDisplay: String
        get() {
            val full = rating.toInt()
            val half = if (rating - full >= 0.5) 1 else 0
            val empty = 5 - full - half
            return "★".repeat(full) + if (half == 1) "½" else "" + "☆".repeat(empty)
        }

    companion object {
        fun extractCity(address: String): String {
            val parts = address.split(",").map { it.trim() }
            return if (parts.size >= 2) parts.last() else ""
        }
    }
}
