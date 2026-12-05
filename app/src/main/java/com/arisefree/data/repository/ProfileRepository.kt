package com.arisefree.data.repository

import com.arisefree.data.db.dao.ProfileDao
import com.arisefree.data.db.dao.AchievementDao
import com.arisefree.data.db.dao.SettingsDao
import com.arisefree.data.model.UserProfile
import com.arisefree.data.model.Achievement
import com.arisefree.data.model.Setting
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao,
    private val achievementDao: AchievementDao,
    private val settingsDao: SettingsDao
) {

    // User Profile
    fun getProfile(userId: String = "default"): Flow<UserProfile?> = profileDao.getById(userId)

    fun getDefaultProfile(): Flow<UserProfile?> = profileDao.getDefault()

    suspend fun insertProfile(profile: UserProfile) = profileDao.insert(profile)

    suspend fun updateProfile(profile: UserProfile) = profileDao.update(profile)

    suspend fun deleteProfile(userId: String) = profileDao.delete(userId)

    // Achievements
    fun getAllAchievements(): Flow<List<Achievement>> = achievementDao.getAll()

    fun getUnlockedAchievements(): Flow<List<Achievement>> = achievementDao.getUnlocked()

    fun getLockedAchievements(): Flow<List<Achievement>> = achievementDao.getLocked()

    fun getAchievementByType(type: String): Flow<Achievement?> = achievementDao.getByType(type)

    fun getUnlockedCount(): Flow<Int> = achievementDao.getUnlockedCount()

    fun getTotalCount(): Flow<Int> = achievementDao.getTotalCount()

    suspend fun insertAchievement(achievement: Achievement) = achievementDao.insert(achievement)

    suspend fun insertAchievements(achievements: List<Achievement>) = achievementDao.insertAll(achievements)

    suspend fun updateAchievement(achievement: Achievement) = achievementDao.update(achievement)

    // Settings
    fun getSetting(key: String): Flow<Setting?> = settingsDao.getByKey(key)

    fun getAllSettings(): Flow<List<Setting>> = settingsDao.getAll()

    suspend fun setSetting(key: String, value: String) = settingsDao.insert(Setting(key, value))

    suspend fun setSettings(settings: List<Setting>) = settingsDao.insertAll(settings)

    suspend fun deleteSetting(key: String) = settingsDao.delete(key)

    suspend fun clearSettings() = settingsDao.clearAll()
}