package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {

    // --- Medicines ---
    @Query("SELECT * FROM medicines ORDER BY doseTiming ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineById(id: Int): Medicine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)


    // --- Food Reminders ---
    @Query("SELECT * FROM food_reminders WHERE date = :date ORDER BY id ASC")
    fun getFoodRemindersForDate(date: String): Flow<List<FoodReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodReminder(reminder: FoodReminder)

    @Update
    suspend fun updateFoodReminder(reminder: FoodReminder)

    @Delete
    suspend fun deleteFoodReminder(reminder: FoodReminder)


    // --- Hydration Logs ---
    @Query("SELECT * FROM hydration_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getHydrationLogsForDate(date: String): Flow<List<HydrationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHydrationLog(log: HydrationLog)

    @Delete
    suspend fun deleteHydrationLog(log: HydrationLog)


    // --- Doctor Appointments ---
    @Query("SELECT * FROM doctor_appointments ORDER BY dateTimeString ASC")
    fun getAllAppointments(): Flow<List<DoctorAppointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: DoctorAppointment)

    @Delete
    suspend fun deleteAppointment(appointment: DoctorAppointment)


    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)
}
