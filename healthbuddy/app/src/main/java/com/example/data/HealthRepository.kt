package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class HealthRepository(private val healthDao: HealthDao) {

    // --- Medicines ---
    val allMedicines: Flow<List<Medicine>> = healthDao.getAllMedicines()

    suspend fun insertMedicine(medicine: Medicine) {
        healthDao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        healthDao.updateMedicine(medicine)
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        healthDao.deleteMedicine(medicine)
    }

    suspend fun markMedicineTaken(medicineId: Int, isTaken: Boolean) {
        val med = healthDao.getMedicineById(medicineId) ?: return
        val now = System.currentTimeMillis()
        val updatedHistory = if (isTaken) {
            if (med.historyTakenTimestamps.isEmpty()) "$now" else "${med.historyTakenTimestamps},$now"
        } else {
            // Remove the last timestamp if untaken
            val parts = med.historyTakenTimestamps.split(",").toMutableList()
            if (parts.isNotEmpty()) parts.removeAt(parts.size - 1)
            parts.joinToString(",")
        }
        
        healthDao.insertMedicine(
            med.copy(
                takenToday = isTaken,
                historyTakenTimestamps = updatedHistory
            )
        )
    }

    // --- Food Reminders ---
    fun getFoodRemindersForDate(date: String): Flow<List<FoodReminder>> {
        return healthDao.getFoodRemindersForDate(date)
    }

    suspend fun ensureFoodRemindersForDate(date: String) {
        val existing = healthDao.getFoodRemindersForDate(date).firstOrNull() ?: emptyList()
        if (existing.isEmpty()) {
            val defaults = listOf(
                FoodReminder(mealType = "Breakfast", time = "08:30 AM", description = "Steamed oats with berries and chia seeds", isDiabetesFriendly = true, date = date),
                FoodReminder(mealType = "Lunch", time = "01:00 PM", description = "Brown rice with steamed salad, paneer/tofu/chicken, soup", isDiabetesFriendly = true, date = date),
                FoodReminder(mealType = "Snack", time = "04:30 PM", description = "Green apple slices or boiled black chana", isDiabetesFriendly = true, date = date),
                FoodReminder(mealType = "Dinner", time = "07:30 PM", description = "Vegetable soup and grilled salmon/tofu with broccoli", isDiabetesFriendly = true, date = date)
            )
            for (item in defaults) {
                healthDao.insertFoodReminder(item)
            }
        }
    }

    suspend fun insertFoodReminder(reminder: FoodReminder) {
        healthDao.insertFoodReminder(reminder)
    }

    suspend fun updateFoodReminder(reminder: FoodReminder) {
        healthDao.updateFoodReminder(reminder)
    }

    suspend fun deleteFoodReminder(reminder: FoodReminder) {
        healthDao.deleteFoodReminder(reminder)
    }

    // --- Hydration ---
    fun getHydrationLogsForDate(date: String): Flow<List<HydrationLog>> {
        return healthDao.getHydrationLogsForDate(date)
    }

    suspend fun addLiquidIntake(liquidType: String, amountMl: Int, date: String) {
        val log = HydrationLog(
            liquidType = liquidType,
            amountMl = amountMl,
            date = date
        )
        healthDao.insertHydrationLog(log)
    }

    suspend fun deleteHydrationLog(log: HydrationLog) {
        healthDao.deleteHydrationLog(log)
    }

    // --- Doctor Appointments ---
    val allAppointments: Flow<List<DoctorAppointment>> = healthDao.getAllAppointments()

    suspend fun insertAppointment(appointment: DoctorAppointment) {
        healthDao.insertAppointment(appointment)
    }

    suspend fun deleteAppointment(appointment: DoctorAppointment) {
        healthDao.deleteAppointment(appointment)
    }

    // --- User Profile (Simulated Firebase Sync support) ---
    val userProfile: Flow<UserProfile?> = healthDao.getUserProfile()

    suspend fun ensureUserProfileCreated() {
        val current = healthDao.getUserProfile().firstOrNull()
        if (current == null) {
            healthDao.insertUserProfile(
                UserProfile(
                    id = 1,
                    name = "John Doe (Patient)",
                    email = "mohithbatchala21@gmail.com",
                    emergencyContactName = "Jane Doe (Spouse)",
                    emergencyContactPhone = "+15550199",
                    isLoggedIn = true
                )
            )
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        healthDao.insertUserProfile(profile)
    }
}
