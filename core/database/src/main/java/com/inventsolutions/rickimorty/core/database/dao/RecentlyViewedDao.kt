package com.inventsolutions.rickimorty.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.inventsolutions.rickimorty.core.database.entity.RecentlyViewedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyViewedDao {
    @Query("SELECT * FROM recently_viewed ORDER BY viewedAt DESC LIMIT :limit")
    fun observeRecentlyViewed(limit: Int): Flow<List<RecentlyViewedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RecentlyViewedEntity)

    @Query("""
        DELETE FROM recently_viewed
        WHERE rowid NOT IN (
            SELECT rowid FROM recently_viewed
            ORDER BY viewedAt DESC
            LIMIT :maxItems
        )
    """)
    suspend fun prune(maxItems: Int)

    @Transaction
    suspend fun record(item: RecentlyViewedEntity, maxItems: Int = 60) {
        upsert(item)
        prune(maxItems)
    }
}
