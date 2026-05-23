package com.example.bricool.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bricool.data.model.ServiceProvider

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val serviceType: String,
    val description: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val phone: String,
    val imageUrl: String
) {
    fun toServiceProvider() = ServiceProvider(
        id = id,
        name = name,
        serviceType = serviceType,
        description = description,
        address = address,
        city = city,
        latitude = latitude,
        longitude = longitude,
        rating = rating,
        phone = phone,
        imageUrl = imageUrl
    )

    companion object {
        fun fromServiceProvider(provider: ServiceProvider) = ProviderEntity(
            id = provider.id,
            name = provider.name,
            serviceType = provider.serviceType,
            description = provider.description,
            address = provider.address,
            city = provider.city,
            latitude = provider.latitude,
            longitude = provider.longitude,
            rating = provider.rating,
            phone = provider.phone,
            imageUrl = provider.imageUrl
        )
    }
}
