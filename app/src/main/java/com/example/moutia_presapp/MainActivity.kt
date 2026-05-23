package com.example.moutia_presapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.bricool.data.local.AppDatabase
import com.example.moutia_presapp.data.repository.OllamaRepository
import com.example.bricool.data.repository.FirebaseRepository
import com.example.bricool.ui.MainViewModel
import com.example.bricool.ui.navigation.SetupNavGraph
import com.example.bricool.ui.theme.BricoolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialisation de la base de données locale Room
        val database = AppDatabase.getDatabase(this)
        val providerDao = database.providerDao()

        // Passage du DAO au repository pour activer le cache local
        val firebaseRepository = FirebaseRepository(providerDao)
        val ollamaRepository = OllamaRepository()

        setContent {
            BricoolTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: MainViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return MainViewModel(
                                    application = this@MainActivity.application,
                                    firebaseRepository = firebaseRepository,
                                    ollamaRepository = ollamaRepository
                                ) as T
                            }
                        }
                    )
                    SetupNavGraph(navController = navController, viewModel = viewModel)
                }
            }
        }
    }
}
