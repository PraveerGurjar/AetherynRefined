package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Database entity representing tab authentication credentials and lock state.
 */
@Entity(tableName = "tab_auth")
data class TabAuthEntity(
    @PrimaryKey val tabId: String,
    val passwordHash: String,
    val isLocked: Boolean = true,
    val failedAttempts: Int = 0,
    val lockedUntilTimestamp: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
