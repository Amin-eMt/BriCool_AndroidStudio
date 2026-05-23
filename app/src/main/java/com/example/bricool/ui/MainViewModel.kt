package com.example.bricool.ui

import android.app.Application
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bricool.data.local.ChatMessageDao
import com.example.bricool.data.local.ChatMessageEntity
import com.example.moutia_presapp.data.repository.OllamaRepository
import com.example.bricool.data.model.ServiceProvider
import com.example.bricool.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val imageUri: String? = null
)

class MainViewModel(
    application: Application,
    private val firebaseRepository: FirebaseRepository,
    private val ollamaRepository: OllamaRepository = OllamaRepository(),
    private val chatMessageDao: ChatMessageDao
) : AndroidViewModel(application) {

    private val _providers = MutableStateFlow<List<ServiceProvider>>(emptyList())
    val providers = _providers.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilterType = MutableStateFlow<String?>(null)
    val selectedFilterType = _selectedFilterType.asStateFlow()

    private val _selectedCity = MutableStateFlow<String?>(null)
    val selectedCity = _selectedCity.asStateFlow()

    private val _filteredProviders = MutableStateFlow<List<ServiceProvider>>(emptyList())
    val filteredProviders = _filteredProviders.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_providers, _searchQuery, _selectedFilterType, _selectedCity) { all, query, filterType, city ->
                all.filter { provider ->
                    val matchesQuery = query.isBlank() ||
                            provider.name.contains(query, ignoreCase = true) ||
                            provider.serviceType.contains(query, ignoreCase = true) ||
                            provider.address.contains(query, ignoreCase = true)
                    val matchesFilter = filterType == null || provider.serviceType.equals(filterType, ignoreCase = true)
                    val matchesCity = city == null || provider.city.equals(city, ignoreCase = true)
                    matchesQuery && matchesFilter && matchesCity
                }
            }.collect { _filteredProviders.value = it }
        }
    }

    // Observation des messages depuis Room (Local Database)
    val chatMessages: StateFlow<List<ChatMessage>> = chatMessageDao.getAllMessages()
        .map { entities -> entities.map { it.toChatMessage() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _selectedProvider = MutableStateFlow<ServiceProvider?>(null)
    val selectedProvider = _selectedProvider.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: String?) {
        _selectedFilterType.value = type
    }

    fun setCity(city: String?) {
        _selectedCity.value = city
    }

    fun getAvailableCities(): List<String> {
        return _providers.value.map { it.city }.filter { it.isNotBlank() }.distinct().sorted()
    }

    fun fetchProviders(serviceType: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = if (serviceType == null) {
                firebaseRepository.getProviders()
            } else {
                firebaseRepository.getProvidersByType(serviceType)
            }
            result.onSuccess {
                _providers.value = it
            }.onFailure {
                _providers.value = emptyList()
            }
            _isLoading.value = false
        }
    }

    fun selectProvider(provider: ServiceProvider) {
        _selectedProvider.value = provider
    }

    fun sendMessage(message: String) {
        viewModelScope.launch {
            // Sauvegarde locale du message utilisateur
            val userMsg = ChatMessage(text = message, isUser = true)
            chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(userMsg))
            
            _isLoading.value = true

            val prompt = """
                You are a service assistant for Bricool.
                The user says: "$message"
                Identify the service type needed (Plumber, Electrician, Cleaning, or Other).
                Return your response in this format:
                Service: [Service Type]
                Message: [Your helpful response to the user]
            """.trimIndent()

            val result = ollamaRepository.chat(prompt)

            result.onSuccess { response ->
                _isLoading.value = false
                // Sauvegarde locale de la réponse IA
                val aiMsg = ChatMessage(text = response, isUser = false)
                chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(aiMsg))

                val detectedType = detectServiceType(response)
                detectedType?.let { fetchProviders(it) }
            }.onFailure {
                _isLoading.value = false
                val fallback = getLocalResponse(message)
                val aiFallbackMsg = ChatMessage(text = fallback, isUser = false)
                chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(aiFallbackMsg))

                val detectedType = detectServiceType(fallback)
                detectedType?.let { fetchProviders(it) }
            }
        }
    }

    fun sendImageMessage(imageUri: String) {
        viewModelScope.launch {
            val userImgMsg = ChatMessage(
                text = "📷 Photo",
                isUser = true,
                imageUri = imageUri
            )
            chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(userImgMsg))
            
            _isLoading.value = true

            try {
                val inputStream = getApplication<Application>().contentResolver
                    .openInputStream(Uri.parse(imageUri))
                val bytes = inputStream?.use { it.readBytes() }

                if (bytes != null) {
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    val result = ollamaRepository.chatWithImage(
                        prompt = "Describe this image in detail in French. What do you see? What objects, people, colors, and scene are present?",
                        imageBase64 = base64
                    )
                    result.onSuccess { response ->
                        val aiResponseMsg = ChatMessage(text = response, isUser = false)
                        chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(aiResponseMsg))
                    }.onFailure { error ->
                        val errorMsg = ChatMessage(text = "Error: ${error.message}", isUser = false)
                        chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(errorMsg))
                    }
                } else {
                    val errorMsg = ChatMessage(text = "Error: Could not read image", isUser = false)
                    chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(errorMsg))
                }
            } catch (e: Exception) {
                val errorMsg = ChatMessage(text = "Error processing image: ${e.message}", isUser = false)
                chatMessageDao.insertMessage(ChatMessageEntity.fromChatMessage(errorMsg))
            }
            _isLoading.value = false
        }
    }

    private fun detectServiceType(response: String): String? {
        return when {
            response.contains("Plumber", ignoreCase = true) -> "Plumber"
            response.contains("Electrician", ignoreCase = true) -> "Electrician"
            response.contains("Cleaning", ignoreCase = true) -> "Cleaning"
            else -> null
        }
    }

    private fun getLocalResponse(message: String): String {
        return when {
            message.contains("plumber", ignoreCase = true) || message.contains("plombier", ignoreCase = true) || message.contains("plumbing", ignoreCase = true) || message.contains("pipe", ignoreCase = true) || message.contains("leak", ignoreCase = true) || message.contains("fuite", ignoreCase = true) || message.contains("faucet", ignoreCase = true) || message.contains("robinet", ignoreCase = true) || message.contains("toilet", ignoreCase = true) || message.contains("wc", ignoreCase = true) ->
                "Service: Plumber\nMessage: I can help you find a plumber! I'll search for available plumbing service providers in your area."

            message.contains("electrician", ignoreCase = true) || message.contains("électricien", ignoreCase = true) || message.contains("electrical", ignoreCase = true) || message.contains("electric", ignoreCase = true) || message.contains("wire", ignoreCase = true) || message.contains("light", ignoreCase = true) || message.contains("lumière", ignoreCase = true) || message.contains("outlet", ignoreCase = true) || message.contains("prise", ignoreCase = true) || message.contains("circuit", ignoreCase = true) || message.contains("power", ignoreCase = true) || message.contains("panne", ignoreCase = true) || message.contains("courant", ignoreCase = true) ->
                "Service: Electrician\nMessage: I can help you find an electrician! Let me search for available electrical service providers."

            message.contains("clean", ignoreCase = true) || message.contains("nettoy", ignoreCase = true) || message.contains("cleaning", ignoreCase = true) || message.contains("maid", ignoreCase = true) || message.contains("femme de ménage", ignoreCase = true) || message.contains("housekeeping", ignoreCase = true) || message.contains("ménage", ignoreCase = true) || message.contains("tidy", ignoreCase = true) || message.contains("rang", ignoreCase = true) || message.contains("vacuum", ignoreCase = true) || message.contains("aspirateur", ignoreCase = true) ->
                "Service: Cleaning\nMessage: I can help you find a cleaning service! Let me search for available cleaning providers."

            message.contains("hello", ignoreCase = true) || message.contains("hi", ignoreCase = true) || message.contains("bonjour", ignoreCase = true) || message.contains("salut", ignoreCase = true) || message.contains("hey", ignoreCase = true) ->
                "Service: Other\nMessage: Hello! I'm Bricool assistant. I can help you find plumbers, electricians, or cleaning services. What do you need help with?"

            message.contains("help", ignoreCase = true) || message.contains("aide", ignoreCase = true) || message.contains("besoin", ignoreCase = true) ->
                "Service: Other\nMessage: I can help you find service providers! Just tell me what you need, for example:\n- \"I need a plumber\" / \"Je cherche un plombier\"\n- \"Find an electrician\" / \"Un électricien\"\n- \"I need cleaning\" / \"Du ménage\""

            message.contains("thank", ignoreCase = true) || message.contains("merci", ignoreCase = true) || message.contains("thanks", ignoreCase = true) ->
                "Service: Other\nMessage: You're welcome! If you need any further assistance, feel free to ask."

            else ->
                "Service: Other\nMessage: I'm not sure what service you need. I can help you find plumbers, electricians, or cleaning services. Could you please specify what you're looking for?\n\nServices disponibles : Plombier, Électricien, Ménage"
        }
    }
    
    fun clearChat() {
        viewModelScope.launch {
            chatMessageDao.deleteAll()
        }
    }
}
