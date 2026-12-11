package com.inventsolutions.rickimorty.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.LocationEntity

@Dao
interface LocationDao {
    @Query("""
        SELECT locations.* FROM locations
        INNER JOIN location_query_cache ON location_query_cache.locationId = locations.id
        WHERE location_query_cache.queryKey = :queryKey
          AND locations.name LIKE '%' || :name || '%' COLLATE NOCASE
          AND (:type IS NULL OR locations.type = :type COLLATE NOCASE)
          AND (:dimension IS NULL OR locations.dimension = :dimension COLLATE NOCASE)
        ORDER BY location_query_cache.pageNumber ASC, location_query_cache.pagePosition ASC
    """)
    fun pagingSource(queryKey: String, name: String, type: String?, dimension: String?): PagingSource<Int, LocationEntity>

    @Query("SELECT * FROM locations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): LocationEntity?

    @Query("SELECT * FROM locations WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Int>): List<LocationEntity>

    @Query("""
        SELECT MAX(locations.updatedAt) FROM locations
        INNER JOIN location_query_cache ON location_query_cache.locationId = locations.id
        WHERE location_query_cache.queryKey = :queryKey
    """)
    suspend fun latestCachedAt(queryKey: String): Long?

    @Upsert
    suspend fun upsertAll(items: List<LocationEntity>)

    @Upsert
    suspend fun upsert(item: LocationEntity)

    @Query("SELECT COUNT(*) FROM location_query_cache WHERE queryKey = :queryKey")
    suspend fun countCachedForQuery(queryKey: String): Int
}