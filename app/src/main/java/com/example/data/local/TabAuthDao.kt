package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Room Database tab authentication.
 */
@Dao
interface TabAuthDao {
    @Query("SELECT * FROM tab_auth WHERE tabId = :tabId")
    suspend fun getTabAuth(tabId: String): TabAuthEntity?

    @Query("SELECT * FROM tab_auth")
    fun getAllTabAuthFlow(): Flow<List<TabAuthEntity>>

    @Query("SELECT * FROM tab_auth")
    suspend fun getAllTabAuth(): List<TabAuthEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(auth: TabAuthEntity)

    @Query("DELETE FROM tab_auth WHERE tabId = :tabId")
    suspend fun deleteTabAuth(tabId: String)

    @Query("DELETE FROM tab_auth")
    suspend fun deleteAllTabAuth()
}
