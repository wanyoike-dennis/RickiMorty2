package com.inventsolutions.rickimorty.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.inventsolutions.rickimorty.core.database.entity.EpisodeEntity

@Dao
interface EpisodeDao {
    @Query("""
        SELECT episodes.* FROM episodes
        INNER JOIN episode_query_cache ON episode_query_cache.episodeId = episodes.id
        WHERE episode_query_cache.queryKey = :queryKey
          AND episodes.name LIKE '%' || :name || '%' COLLATE NOCASE
          AND (:seasonCode IS NULL OR episodes.code LIKE :seasonCode || '%')
        ORDER BY episode_query_cache.pageNumber ASC, episode_query_cache.pagePosition ASC
    """)
    fun pagingSource(queryKey: String, name: String, seasonCode: String?): PagingSource<Int, EpisodeEntity>

    @Query("SELECT * FROM episodes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): EpisodeEntity?

    @Query("SELECT * FROM episodes WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Int>): List<EpisodeEntity>

    @Query("""
        SELECT MAX(episodes.updatedAt) FROM episodes
        INNER JOIN episode_query_cache ON episode_query_cache.episodeId = episodes.id
        WHERE episode_query_cache.queryKey = :queryKey
    """)
    suspend fun latestCachedAt(queryKey: String): Long?

    @Upsert
    suspend fun upsertAll(items: List<EpisodeEntity>)

    @Upsert
    suspend fun upsert(item: EpisodeEntity)

    @Query("SELECT COUNT(*) FROM episode_query_cache WHERE queryKey = :queryKey")
    suspend fun countCachedForQuery(queryKey: String): Int
}