package com.example.data

import kotlinx.coroutines.flow.Flow

class RotationRuleRepository(
    private val dao: AppRotationRuleDao,
) {
    val allRules: Flow<List<AppRotationRule>> = dao.observeAllRules()

    suspend fun getActiveRulesMap(): Map<String, AppRotationRule> =
        dao.getActiveRules().associateBy { it.packageName }

    suspend fun setRule(packageName: String, appName: String, modeKey: String, isEnabled: Boolean = true) {
        dao.upsertRule(
            AppRotationRule(
                packageName = packageName,
                appName = appName,
                modeKey = modeKey,
                isEnabled = isEnabled,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun setBatchRules(apps: List<Pair<String, String>>, modeKey: String) {
        val now = System.currentTimeMillis()
        dao.upsertRules(
            apps.map { (packageName, appName) ->
                AppRotationRule(
                    packageName = packageName,
                    appName = appName,
                    modeKey = modeKey,
                    isEnabled = true,
                    updatedAt = now,
                )
            },
        )
    }

    suspend fun removeRule(packageName: String) {
        dao.deleteRule(packageName)
    }

    suspend fun clearAllRules() {
        dao.deleteAllRules()
    }
}
