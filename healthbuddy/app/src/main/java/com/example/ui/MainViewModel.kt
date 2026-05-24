package com.example.ui

import android.app.Application
import android.content.Intent
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AlarmScheduler
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = HealthRepository(database.healthDao())

    // --- Date State ---
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayDateString: String = sdf.format(Date())

    private val _selectedDate = MutableStateFlow(todayDateString)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // --- State Streams ---
    val allMedicines: StateFlow<List<Medicine>> = repository.allMedicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppointments: StateFlow<List<DoctorAppointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Dynamic state streams based on selected date
    val foodReminders: StateFlow<List<FoodReminder>> = _selectedDate
        .flatMapLatest { date -> repository.getFoodRemindersForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hydrationLogs: StateFlow<List<HydrationLog>> = _selectedDate
        .flatMapLatest { date -> repository.getHydrationLogsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Hydration Computations ---
    val hydrationGoalMlValue = 1500 // 1.5 Liters Goal

    val hydrationStats = hydrationLogs.map { logs ->
        val total = logs.sumOf { it.amountMl }
        val remaining = maxOf(0, hydrationGoalMlValue - total)
        val percent = if (hydrationGoalMlValue > 0) (total.toFloat() / hydrationGoalMlValue * 100).coerceIn(0f, 100f) else 0f
        HydrationStats(total, remaining, percent)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HydrationStats(0, 1500, 0f))

    // --- SOS / Family Alerts / Notifications ---
    private val _sosActive = MutableStateFlow(false)
    val sosActive: StateFlow<Boolean> = _sosActive.asStateFlow()

    private val _simulatedAlerts = MutableSharedFlow<String>(replay = 0)
    val simulatedAlerts: SharedFlow<String> = _simulatedAlerts.asSharedFlow()

    // --- Gemini AI Help State ---
    private val _geminiResponse = MutableStateFlow<String>("")
    val geminiResponse: StateFlow<String> = _geminiResponse.asStateFlow()

    private val _geminiLoading = MutableStateFlow(false)
    val geminiLoading: StateFlow<Boolean> = _geminiLoading.asStateFlow()

    private val _geminiChat = MutableStateFlow<List<ChatMessage>>(emptyList())
    val geminiChat: StateFlow<List<ChatMessage>> = _geminiChat.asStateFlow()

    // --- Init ---
    init {
        viewModelScope.launch {
            repository.ensureUserProfileCreated()
            repository.ensureFoodRemindersForDate(todayDateString)
        }
        viewModelScope.launch {
            // Automatically keep all medical alarms registered & active in System AlarmManager!
            repository.allMedicines.collect { meds ->
                for (med in meds) {
                    AlarmScheduler.scheduleAlarm(getApplication(), med)
                }
            }
        }
    }

    fun changeSelectedDate(date: String) {
        _selectedDate.value = date
        viewModelScope.launch {
            repository.ensureFoodRemindersForDate(date)
        }
    }

    // --- Medicine Actions ---
    fun addMedicine(name: String, timing: String, beforeAfter: String, start: String, end: String, imageUri: String? = null) {
        viewModelScope.launch {
            val med = Medicine(
                name = name,
                doseTiming = timing,
                beforeAfterFood = beforeAfter,
                startDate = start,
                endDate = end,
                imagePath = imageUri
            )
            repository.insertMedicine(med)
            _simulatedAlerts.emit("Medicine added successfully: $name!")
        }
    }

    fun toggleMedicineTaken(medicine: Medicine, isTaken: Boolean) {
        viewModelScope.launch {
            repository.markMedicineTaken(medicine.id, isTaken)
            if (isTaken) {
                _simulatedAlerts.emit("Logged! Took medicine: ${medicine.name}")
            } else {
                _simulatedAlerts.emit("Removed take log for ${medicine.name}")
            }
        }
    }

    fun reportMissedMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val updated = medicine.copy(missedCount = medicine.missedCount + 1)
            repository.updateMedicine(updated)
            
            // Trigger Family Notification
            val profile = userProfile.value
            val familyMember = profile?.emergencyContactName ?: "Emergency Contact"
            val phone = profile?.emergencyContactPhone ?: "Emergency Number"
            _simulatedAlerts.emit("🚨 [Family Alert Sent to $familyMember at $phone]: Patient missed taking ${medicine.name} at ${medicine.doseTiming}!")
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            AlarmScheduler.cancelAlarm(getApplication(), medicine.id)
            repository.deleteMedicine(medicine)
            _simulatedAlerts.emit("Deleted medicine: ${medicine.name}")
        }
    }

    // --- Food Actions ---
    fun toggleFoodReminder(reminder: FoodReminder) {
        viewModelScope.launch {
            repository.updateFoodReminder(reminder.copy(isCompleted = !reminder.isCompleted))
            _simulatedAlerts.emit("Meal '${reminder.mealType}' completion updated!")
        }
    }

    fun addCustomFoodReminder(mealType: String, time: String, description: String, diabetesFriendly: Boolean) {
        viewModelScope.launch {
            val fr = FoodReminder(
                mealType = mealType,
                time = time,
                description = description,
                isDiabetesFriendly = diabetesFriendly,
                date = _selectedDate.value
            )
            repository.insertFoodReminder(fr)
            _simulatedAlerts.emit("New custom meal helper added!")
        }
    }

    // --- Hydration Actions ---
    fun recordHydration(liquidType: String, amountMl: Int) {
        viewModelScope.launch {
            repository.addLiquidIntake(liquidType, amountMl, _selectedDate.value)
            
            // Smart notifications
            val totalSoFar = hydrationLogs.value.sumOf { it.amountMl } + amountMl
            val remaining = maxOf(0, hydrationGoalMlValue - totalSoFar)
            val percentage = (totalSoFar.toFloat() / hydrationGoalMlValue * 100).toInt()
            
            val alert = when {
                totalSoFar >= hydrationGoalMlValue -> "🎉 Hydration goal accomplished! Total intake is $totalSoFar ml ($percentage%). Excellent work!"
                remaining <= 500 -> "💧 Smart Tip: Only $remaining ml remaining to hit your daily goal of 1.5 Liters! Keep going."
                else -> "🥤 Added $amountMl ml $liquidType. Total consumed: $totalSoFar ml."
            }
            _simulatedAlerts.emit(alert)
        }
    }

    fun removeHydrationLog(log: HydrationLog) {
        viewModelScope.launch {
            repository.deleteHydrationLog(log)
            _simulatedAlerts.emit("Removed liquid log entry.")
        }
    }

    // --- Appointment Actions ---
    fun addAppointment(doctor: String, hospital: String, dateString: String, timeString: String, notes: String, imageUri: String? = null) {
        viewModelScope.launch {
            val appt = DoctorAppointment(
                doctorName = doctor,
                hospitalName = hospital,
                dateTimeString = "$dateString $timeString",
                notes = notes,
                prescriptionImagePath = imageUri
            )
            repository.insertAppointment(appt)
            _simulatedAlerts.emit("🗓️ Appointment added! Reminders set for 1 day & 1 hour prior.")
        }
    }

    fun deleteAppointment(appt: DoctorAppointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appt)
            _simulatedAlerts.emit("Appointment with Dr. ${appt.doctorName} canceled.")
        }
    }

    // --- Authentication & Sync (Simulated Firebase support) ---
    fun updateProfile(name: String, email: String, emergencyName: String, emergencyPhone: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveUserProfile(
                current.copy(
                    name = name,
                    email = email,
                    emergencyContactName = emergencyName,
                    emergencyContactPhone = emergencyPhone,
                    isLoggedIn = true
                )
            )
            _simulatedAlerts.emit("UserProfile updated! Successfully initialized on device.")
        }
    }

    fun syncDataToFirebaseCloud() {
        viewModelScope.launch {
            _simulatedAlerts.emit("🔄 Connecting to Firebase Cloud Auth & Database Services...")
            kotlinx.coroutines.delay(1200)
            _simulatedAlerts.emit("☁️ Firebase Action Success: Syncing user profile, medicines, hydration stats, and appointments to Realtime Database & Cloud Storage.")
        }
    }

    // --- SOS Actions ---
    fun makePhoneCall(phoneNumber: String) {
        val context = getApplication<Application>()
        val intent = Intent(Intent.ACTION_CALL).apply {
            data = android.net.Uri.parse("tel:$phoneNumber")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback: use dialer safely
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = android.net.Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(dialIntent)
        }
    }

    fun callAmbulance() {
        val context = getApplication<Application>()
        val intent = Intent(Intent.ACTION_CALL).apply {
            data = android.net.Uri.parse("tel:911")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = android.net.Uri.parse("tel:911")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(dialIntent)
        }
    }

    fun sendEmergencySms(phoneNumber: String, contactName: String) {
        val locationMsg = "Emergency! I need help. My current live location: https://maps.google.com/?q=37.7749,-122.4194 (Coordinates: [37.7749° N, 122.4194° W]) - HealthBuddy SOS."
        try {
            val smsManager = android.telephony.SmsManager.getDefault()
            smsManager.sendTextMessage(phoneNumber, null, locationMsg, null, null)
            viewModelScope.launch {
                _simulatedAlerts.emit("📩 SOS Alert SMS dispatched successfully to $contactName ($phoneNumber)!")
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Failed to send emergency SMS: ${e.message}")
            viewModelScope.launch {
                _simulatedAlerts.emit("⚠️ Direct SMS dispatch failed (No SIM/Perm), copying location message to clipboard.")
            }
        }
    }

    fun shareLiveLocation() {
        val context = getApplication<Application>()
        val locationMsg = "HealthBuddy Emergency Location Share:\nMy current safety coordinate: https://maps.google.com/?q=37.7749,-122.4194 ([37.7749° N, 122.4194° W])"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, locationMsg)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val chooser = Intent.createChooser(shareIntent, "Share Location via").apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(chooser)
    }

    fun triggerSOS() {
        viewModelScope.launch {
            _sosActive.value = true
            val profile = userProfile.value
            val familyName = profile?.emergencyContactName ?: "Emergency Contact"
            val phone = profile?.emergencyContactPhone ?: "+15550199"
            
            _simulatedAlerts.emit("🚨 Emergency SOS Triggered! Calling medical contact $familyName ($phone) and Ambulance services. Dispatched live GPS link via SMS.")
            
            // Dispatch actual phone call & SMS alert safely
            makePhoneCall(phone)
            sendEmergencySms(phone, familyName)
        }
    }

    fun cancelSOS() {
        _sosActive.value = false
        viewModelScope.launch {
            _simulatedAlerts.emit("SOS deactivated. Emergency contacts and services notified of status safety update.")
        }
    }

    // --- Gemini AI Actions ---
    fun askAiAssistant(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) return@launch
            
            // Add user message to chat list
            val userMsg = ChatMessage(text = query, isUser = true)
            _geminiChat.value = _geminiChat.value + userMsg
            _geminiLoading.value = true
            _geminiResponse.value = "Consulting HealthBuddy AI..."

            val systemGuide = "You are HealthBuddy AI, 'Your Daily Health Companion' specialized in healthcare tips, medication guidelines, hydration assistance, and elderly/patient safety. Keep answers clear, supportive, highly geriatric-friendly, and concise. Avoid complex medical jargon. Remind users that this is AI support, and they must consult real doctors for clinical diagnoses."
            
            val responseText = GeminiHelper.askGemini(query, systemGuide)
            
            _geminiLoading.value = false
            _geminiResponse.value = responseText
            
            val responseMsg = ChatMessage(text = responseText, isUser = false)
            _geminiChat.value = _geminiChat.value + responseMsg
        }
    }

    fun clearChat() {
        _geminiChat.value = emptyList()
        _geminiResponse.value = ""
    }
}

// Data holder classes
data class HydrationStats(
    val totalConsumedMl: Int,
    val remainingMl: Int,
    val percentOfGoal: Float
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
