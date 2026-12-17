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
          AND locations.name COLLATE NOCASE LIKE :namePattern ESCAPE '\\'
          AND (:typePattern IS NULL OR locations.type COLLATE NOCASE LIKE :typePattern ESCAPE '\\')
          AND (:dimensionPattern IS NULL OR locations.dimension COLLATE NOCASE LIKE :dimensionPattern ESCAPE '\\')
        ORDER BY location_query_cache.pageNumber ASC, location_query_cache.pagePosition ASC
    """)
    fun pagingSource(
        queryKey: String,
        namePattern: String,
        typePattern: String?,
        dimensionPattern: String?
    ): PagingSource<Int, LocationEntity>

    @Query("SELECT * FROM locations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): LocationEntity?

    @Query("SELECT * FROM locations WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Int>): List<LocationEntity>

    @Upsert
    suspend fun upsertAll(items: List<LocationEntity>)

    @Upsert
    suspend fun upsert(item: LocationEntity)
}
