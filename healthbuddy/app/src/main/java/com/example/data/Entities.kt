package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val doseTiming: String, // e.g. "08:00 AM" or "02:00 PM"
    val beforeAfterFood: String, // "Before Food" or "After Food" or "With Food"
    val startDate: String,
    val endDate: String,
    val takenToday: Boolean = false,
    val missedCount: Int = 0,
    val imagePath: String? = null,
    val historyTakenTimestamps: String = "" // Comma-separated timestamps e.g. "1716550000000,1716636400000"
)

@Entity(tableName = "food_reminders")
data class FoodReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snack"
    val time: String, // e.g., "08:30 AM"
    val description: String,
    val isDiabetesFriendly: Boolean = false,
    val isCompleted: Boolean = false,
    val date: String // YYYY-MM-DD to track daily completion
)

@Entity(tableName = "hydration_logs")
data class HydrationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val liquidType: String, // "Water", "Milk", "Juice", "ORS", "Soup", "Tea", "Coffee"
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String // YYYY-MM-DD
)

@Entity(tableName = "doctor_appointments")
data class DoctorAppointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doctorName: String,
    val hospitalName: String,
    val dateTimeString: String, // YYYY-MM-DD HH:MM
    val notes: String = "",
    val prescriptionImagePath: String? = null,
    val remindedOneDayBefore: Boolean = false,
    val remindedOneHourBefore: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "John Doe",
    val email: String = "user@example.com",
    val emergencyContactName: String = "Jane Doe (Wife)",
    val emergencyContactPhone: String = "+15550199",
    val emergencyContactName2: String = "Robert Doe (Son)",
    val emergencyContactPhone2: String = "+15550200",
    val emergencyContactName3: String = "Mary Smith (Daughter)",
    val emergencyContactPhone3: String = "+15550300",
    val emergencyContactName4: String = "Dr. Allan (Family Doctor)",
    val emergencyContactPhone4: String = "+15550400",
    val isLoggedIn: Boolean = false
)
