package com.example.moutia_presapp.data.repository

import com.example.moutia_presapp.data.model.ServiceProvider
import com.example.moutia_presapp.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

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
            Result.success(providers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProvidersByType(serviceType: String): Result<List<ServiceProvider>> {
        return try {
            val snapshot = firestore.collection("providers")
                .whereEqualTo("serviceType", serviceType)
                .get().await()
            val providers = snapshot.toObjects(ServiceProvider::class.java)
            Result.success(providers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
