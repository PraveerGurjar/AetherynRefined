package com.example.data.local

import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

/**
 * Repository for managing hashed PIN/password credentials and authentication status in Room Database.
 */
class TabAuthRepository(private val tabAuthDao: TabAuthDao) {

    val allTabAuthFlow: Flow<List<TabAuthEntity>> = tabAuthDao.getAllTabAuthFlow()

    suspend fun getTabAuth(tabId: String): TabAuthEntity? {
        return tabAuthDao.getTabAuth(tabId)
    }

    suspend fun getAllTabAuth(): List<TabAuthEntity> {
        return tabAuthDao.getAllTabAuth()
    }

    suspend fun saveTabAuth(entity: TabAuthEntity) {
        tabAuthDao.insertOrUpdate(entity)
    }

    suspend fun setPinForTab(tabId: String, pin: String): TabAuthEntity {
        val hash = hashPin(pin)
        val entity = TabAuthEntity(
            tabId = tabId,
            passwordHash = hash,
            isLocked = true,
            failedAttempts = 0,
            lockedUntilTimestamp = 0L,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        tabAuthDao.insertOrUpdate(entity)
        return entity
    }

    suspend fun verifyAndUnlock(tabId: String, pin: String): UnlockResult {
        val auth = tabAuthDao.getTabAuth(tabId) ?: return UnlockResult.NotFound

        if (System.currentTimeMillis() < auth.lockedUntilTimestamp) {
            val remainingMs = auth.lockedUntilTimestamp - System.currentTimeMillis()
            val remainingMins = (remainingMs / 60_000) + 1
            return UnlockResult.LockedOut(remainingMins)
        }

        val inputHash = hashPin(pin)
        return if (inputHash == auth.passwordHash) {
            val unlockedEntity = auth.copy(
                isLocked = false,
                failedAttempts = 0,
                lockedUntilTimestamp = 0L,
                updatedAt = System.currentTimeMillis()
            )
            tabAuthDao.insertOrUpdate(unlockedEntity)
            UnlockResult.Success(unlockedEntity)
        } else {
            val newFailed = auth.failedAttempts + 1
            val updated = auth.copy(
                failedAttempts = newFailed,
                updatedAt = System.currentTimeMillis()
            )
            tabAuthDao.insertOrUpdate(updated)
            UnlockResult.IncorrectPin(newFailed)
        }
    }

    suspend fun recordPenalty(tabId: String, lockUntilTimestamp: Long) {
        val auth = tabAuthDao.getTabAuth(tabId) ?: return
        val updated = auth.copy(
            failedAttempts = 0,
            lockedUntilTimestamp = lockUntilTimestamp,
            isLocked = true,
            updatedAt = System.currentTimeMillis()
        )
        tabAuthDao.insertOrUpdate(updated)
    }

    suspend fun lockTab(tabId: String) {
        val auth = tabAuthDao.getTabAuth(tabId) ?: return
        val updated = auth.copy(
            isLocked = true,
            updatedAt = System.currentTimeMillis()
        )
        tabAuthDao.insertOrUpdate(updated)
    }

    suspend fun unlockTabWithoutPin(tabId: String) {
        val auth = tabAuthDao.getTabAuth(tabId) ?: return
        val updated = auth.copy(
            isLocked = false,
            failedAttempts = 0,
            updatedAt = System.currentTimeMillis()
        )
        tabAuthDao.insertOrUpdate(updated)
    }

    suspend fun removeTabAuth(tabId: String) {
        tabAuthDao.deleteTabAuth(tabId)
    }

    suspend fun clearAll() {
        tabAuthDao.deleteAllTabAuth()
    }

    companion object {
        fun hashPin(pin: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}

sealed class UnlockResult {
    data class Success(val entity: TabAuthEntity) : UnlockResult()
    data class IncorrectPin(val newFailedCount: Int) : UnlockResult()
    data class LockedOut(val remainingMinutes: Long) : UnlockResult()
    object NotFound : UnlockResult()
}
