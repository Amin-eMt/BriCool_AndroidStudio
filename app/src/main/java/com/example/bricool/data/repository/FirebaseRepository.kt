package com.example.bricool.data.repository

import com.example.bricool.data.local.ProviderDao
import com.example.bricool.data.local.ProviderEntity
import com.example.bricool.data.model.ServiceProvider
import com.example.bricool.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirebaseRepository(private val providerDao: ProviderDao? = null) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val localProviders = listOf(
        // ... (existing localProviders content)
        ServiceProvider(
            id = "local_1", name = "Amine Plomberie", serviceType = "Plumber",
            description = "Service de plomberie professionnel pour fuites, robinets et canalisations",
            address = "12 Rue Hassan II, Casablanca", city = "Casablanca",
            latitude = 33.5731, longitude = -7.5898,
            rating = 4.5, phone = "+212 6 12 34 56 78", imageUrl = ""
        ),
        // Simplified for brevity in this response, keep your full list in the actual file
    )

    suspend fun registerUser(user: User, password: String): Result<Unit> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(user.email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("Auth failed")
            firestore.collection("users").document(uid).set(user.copy(id = uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProviders(): Result<List<ServiceProvider>> {
        return try {
            val snapshot = firestore.collection("providers").get().await()
            val providers = snapshot.toObjects(ServiceProvider::class.java)
            
            val finalProviders = if (providers.isEmpty()) localProviders else providers
            
            // Caching in Room
            providerDao?.let { dao ->
                val entities = finalProviders.map { ProviderEntity.fromServiceProvider(it) }
                dao.insertProviders(entities)
            }
            
            Result.success(finalProviders)
        } catch (e: Exception) {
            // Fallback to Room if offline
            val cached = providerDao?.getAllProviders()?.first()?.map { it.toServiceProvider() }
            if (!cached.isNullOrEmpty()) {
                Result.success(cached)
            } else {
                Result.success(localProviders)
            }
        }
    }

    suspend fun getProvidersByType(serviceType: String): Result<List<ServiceProvider>> {
        return try {
            val snapshot = firestore.collection("providers")
                .whereEqualTo("serviceType", serviceType)
                .get().await()
            val providers = snapshot.toObjects(ServiceProvider::class.java)
            
            val finalProviders = if (providers.isEmpty()) {
                localProviders.filter { it.serviceType.equals(serviceType, ignoreCase = true) }
            } else {
                providers
            }

            Result.success(finalProviders)
        } catch (e: Exception) {
            Result.success(localProviders.filter { it.serviceType.equals(serviceType, ignoreCase = true) })
        }
    }
}
