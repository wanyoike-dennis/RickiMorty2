package com.inventsolutions.rickimorty.data.local

import androidx.paging.PagingSource
import com.inventsolutions.rickimorty.core.database.dao.CharacterDao
import com.inventsolutions.rickimorty.core.database.dao.CharacterQueryCacheDao
import com.inventsolutions.rickimorty.core.database.entity.CharacterEntity
import javax.inject.Inject

class CharacterLocalDataSource @Inject constructor(
    private val characterDao: CharacterDao,
    private val queryCacheDao: CharacterQueryCacheDao
) {
    fun pagingSource(
        queryKey: String,
        name: String,
        status: String?,
        species: String?,
        gender: String?
    ): PagingSource<Int, CharacterEntity> = characterDao.pagingSource(
        queryKey = queryKey,
        name = name,
        status = status,
        species = species,
        gender = gender
    )

    suspend fun upsert(characters: List<CharacterEntity>) =
        characterDao.upsertCharacters(characters)

    suspend fun clear() = characterDao.clearCharacters()
}