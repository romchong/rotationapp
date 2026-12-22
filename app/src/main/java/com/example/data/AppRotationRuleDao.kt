package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppRotationRuleDao {
    @Query("SELECT * FROM app_rotation_rules ORDER BY appName ASC")
    fun observeAllRules(): Flow<List<AppRotationRule>>

    @Query("SELECT * FROM app_rotation_rules WHERE isEnabled = 1")
    suspend fun getActiveRules(): List<AppRotationRule>

    @Query("SELECT * FROM app_rotation_rules WHERE packageName = :packageName LIMIT 1")
    suspend fun getRuleForPackage(packageName: String): AppRotationRule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRule(rule: AppRotationRule)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRules(rules: List<AppRotationRule>)

    @Query("DELETE FROM app_rotation_rules WHERE packageName = :packageName")
    suspend fun deleteRule(packageName: String)

    @Query("DELETE FROM app_rotation_rules")
    suspend fun deleteAllRules()
}
