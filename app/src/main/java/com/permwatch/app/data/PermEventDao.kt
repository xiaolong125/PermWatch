package com.permwatch.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PermEventDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<PermEventEntity>): List<Long>

    @Query("SELECT * FROM perm_events ORDER BY accessTime DESC LIMIT :limit")
    fun observeRecentEvents(limit: Int = 500): Flow<List<PermEventEntity>>

    @Query(
        """
        SELECT packageName, appName, COUNT(*) as totalCount, MAX(accessTime) as latestTime
        FROM perm_events
        GROUP BY packageName
        ORDER BY latestTime DESC
        """
    )
    fun observeAppSummaries(): Flow<List<AppPermSummary>>

    @Query("SELECT COUNT(*) FROM perm_events")
    fun observeTotalCount(): Flow<Int>

    @Query("DELETE FROM perm_events WHERE accessTime < :cutoffMs")
    suspend fun deleteOlderThan(cutoffMs: Long): Int

    @Query(
        """
        DELETE FROM perm_events
        WHERE id NOT IN (
            SELECT id FROM perm_events ORDER BY accessTime DESC LIMIT :maxRows
        )
        """
    )
    suspend fun trimToLatest(maxRows: Int): Int

    @Query("DELETE FROM perm_events")
    suspend fun clearAll()
}
