package com.example.data.dao

import androidx.room.*
import com.example.data.model.SensiProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface SensiProfileDao {
    @Query("SELECT * FROM sensi_profiles ORDER BY id DESC")
    fun getAllProfilesFlow(): Flow<List<SensiProfile>>

    @Query("SELECT * FROM sensi_profiles WHERE isPredefined = 1")
    suspend fun getPredefinedProfiles(): List<SensiProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SensiProfile)

    @Delete
    suspend fun deleteProfile(profile: SensiProfile)

    @Query("DELETE FROM sensi_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Int)
}
