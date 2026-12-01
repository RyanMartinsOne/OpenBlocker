package com.martins.openblocker.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedSiteDao {
    @Query("SELECT * FROM blocked_sites ORDER BY domain")
    fun observeAll(): Flow<List<BlockedSiteEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(site: BlockedSiteEntity)

    @Delete
    suspend fun delete(site: BlockedSiteEntity)
}