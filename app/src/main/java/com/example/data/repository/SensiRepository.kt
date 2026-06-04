package com.example.data.repository

import com.example.data.dao.SensiProfileDao
import com.example.data.model.SensiProfile
import kotlinx.coroutines.flow.Flow

class SensiRepository(private val sensiProfileDao: SensiProfileDao) {
    val allProfiles: Flow<List<SensiProfile>> = sensiProfileDao.getAllProfilesFlow()

    suspend fun insertProfile(profile: SensiProfile) {
        sensiProfileDao.insertProfile(profile)
    }

    suspend fun deleteProfile(profile: SensiProfile) {
        sensiProfileDao.deleteProfile(profile)
    }

    suspend fun deleteProfileById(profileId: Int) {
        sensiProfileDao.deleteProfileById(profileId)
    }
}
