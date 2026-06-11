package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class AssistantState {
    object Idle : AssistantState()
    object Typing : AssistantState()
    data class Success(val message: String) : AssistantState()
}

data class Message(
    val sender: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class PharmacyViewModel(application: Application) : AndroidViewModel(application) {

    private val db: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "village_pharmacy_db"
    ).build()

    private val repository = PharmacyRepository(db)

    // ==========================================
    // DATA STATE FLOWS
    // ==========================================
    val allMedicines: StateFlow<List<Medicine>> = repository.allMedicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prescriptions: StateFlow<List<Prescription>> = repository.allPrescriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state filters
    val selectedCategory = MutableStateFlow("All")
    val searchQuery = MutableStateFlow("")
    val selectedLanguage = MutableStateFlow("en") // "en" for English, "hi" for Hindi/हिंदी

    // User Profile Information
    val patientName = MutableStateFlow("Ramesh Kumar Sharma")
    val patientAgeGender = MutableStateFlow("52 Years • Male")
    val patientAddress = MutableStateFlow("Sector 4, Sonapur Village, UP")
    val patientPhone = MutableStateFlow("+91 98765 43210")

    val filteredMedicines: StateFlow<List<Medicine>> = combine(
        allMedicines,
        selectedCategory,
        searchQuery
    ) { meds, category, query ->
        var result = meds
        if (category != "All") {
            result = result.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (query.isNotEmpty()) {
            result = result.filter { it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart Calculation Flows
    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartItemCount: StateFlow<Int> = cartItems.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // AI Assistant state
    private val _chatMessages = MutableStateFlow<List<Message>>(
        listOf(
            Message(
                sender = "assistant",
                text = "Namaste! 🙏 Welcome to Gramin Pharmacy. I am your health helper. You can write to me, click standard questions below, or upload a prescription, and I will gladly assist you."
            )
        )
    )
    val chatMessages: StateFlow<List<Message>> = _chatMessages.asStateFlow()

    private val _assistantState = MutableStateFlow<AssistantState>(AssistantState.Idle)
    val assistantState: StateFlow<AssistantState> = _assistantState.asStateFlow()

    // Transaction & Process animations states
    val isUploadingPrescription = MutableStateFlow(false)
    val prescriptionUploadProgress = MutableStateFlow(0f)
    val isPlacingOrder = MutableStateFlow(false)
    val showOrderSuccessAnimation = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            // Seed database with friendly medications
            repository.checkAndSeedDatabase()
        }
    }

    // ==========================================
    // CART OPERATIONS
    // ==========================================
    fun addToCart(medicine: Medicine, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(medicine, qty)
        }
    }

    fun updateCartQuantity(medicineId: Int, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(medicineId, newQty)
        }
    }

    fun removeFromCart(medicineId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(medicineId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // ==========================================
    // PRESCRIPTION UPLOADS & GEMINI PARSING
    // ==========================================
    fun uploadPrescriptionSimulation(prescriptionName: String, prescriptionText: String) {
        viewModelScope.launch {
            isUploadingPrescription.value = true
            prescriptionUploadProgress.value = 0f

            // Animate beautiful upload progress for villager visual clarity
            for (i in 1..10) {
                delay(120)
                prescriptionUploadProgress.value = i * 0.1f
            }

            // Create prescription item
            val prescription = Prescription(
                imageUri = prescriptionName,
                timestamp = System.currentTimeMillis(),
                status = "Pending",
                notes = "Pharma checking details...",
                extractedMedicines = "Scanning prescription..."
            )
            repository.insertPrescription(prescription)
            isUploadingPrescription.value = false

            // Start async Gemini analysis to extract prescribed items and assist the user!
            viewModelScope.launch {
                val prompt = """
                    You are a helpful pharmacist for rural patients. A patient uploaded a prescription with these contents: 
                    $prescriptionText
                    
                    Identify which medicines the patient needs. Return a simple friendly list of medicines found in the prescription. 
                    Structure your reply exactly as follows:
                    1. Name of Medicine (Dosage) -> Simple explanation of what it does
                    
                    Be very reassuring and clear for villagers. Give brief instructions on dosage.
                """.trimIndent()

                val result = GeminiApiHelper.getGeminiResponse(
                    prompt = prompt,
                    systemInstruction = "You are a warm, supportive rural pharmacy assistant. Speak with care, keeping explanations simple, using friendly accessible terminology and giving reassurance."
                )

                // Update the prescription with the extracted text
                // Select latest inserted prescription
                val list = repository.allPrescriptions.first()
                val latest = list.firstOrNull()
                if (latest != null) {
                    repository.updatePrescription(
                        latest.copy(
                            status = "Verified",
                            notes = "Digitally Verified by Chief Pharmacist Sharma",
                            extractedMedicines = result
                        )
                    )
                }

                // Push a helpful message from assistant to Chat automatically
                addAssistantMessage("I have analyzed your prescription for '$prescriptionName'! Chief Pharmacist Sharma verified it. Here are the tablets identified: \n\n$result")
            }
        }
    }

    // ==========================================
    // CHECKOUT PROCESS WITH ANIMATION
    // ==========================================
    fun checkoutCart(address: String) {
        viewModelScope.launch {
            isPlacingOrder.value = true
            delay(1500) // Beautiful simulated loading spinner

            val placedOrder = repository.placeOrder(address)
            isPlacingOrder.value = false

            if (placedOrder != null) {
                showOrderSuccessAnimation.value = true
            }
        }
    }

    fun dismissOrderSuccess() {
        showOrderSuccessAnimation.value = false
    }

    // ==========================================
    // VILLAGE AI ASSISTANT CHAT
    // ==========================================
    fun sendUserChatMessage(text: String) {
        if (text.isEmpty()) return
        val userMsg = Message(sender = "user", text = text)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _assistantState.value = AssistantState.Typing
            delay(1000) // Simulated typing delay for visual rhythm

            val sysInstruction = """
                You are a supportive, warm health guide for villages ('Gramin Swasthya Sathi'). 
                Patients are villagers who might struggle with reading complex medical terms.
                1. Always talk in simple terms. Avoid high developer jargon.
                2. Mention simple precautions (e.g. 'Take with warm water after eating').
                3. Tell them to consult their local village doctor for severe symptoms.
                4. Maintain a reassuring, friendly, caring Indian rural health helper personality.
            """.trimIndent()

            val reply = GeminiApiHelper.getGeminiResponse(text, sysInstruction)
            
            _chatMessages.value = _chatMessages.value + Message(sender = "assistant", text = reply)
            _assistantState.value = AssistantState.Success(reply)
        }
    }

    private fun addAssistantMessage(text: String) {
        _chatMessages.value = _chatMessages.value + Message(sender = "assistant", text = text)
    }

    // Simulate placing a direct order from prescription or helper
    fun placePresetOrder(medSummary: String, total: Double) {
        viewModelScope.launch {
            val directOrder = Order(
                timestamp = System.currentTimeMillis(),
                status = "Received",
                deliveryText = "Order received! Express delivery to your village home matches prescription notes.",
                isPrescriptionVerified = true,
                medicinesSummary = medSummary,
                totalAmount = total
            )
            repository.placeDirectOrder(directOrder)
            showOrderSuccessAnimation.value = true
        }
    }
}
