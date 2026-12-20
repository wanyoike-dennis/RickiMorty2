package com.inventsolutions.rickimorty.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "location_query_cache",
    primaryKeys = ["queryKey", "locationId"],
    indices = [Index(value = ["queryKey", "pageNumber", "pagePosition"])]
)
data class LocationQueryEntity(
    val queryKey: String,
    val locationId: Int,
    val pageNumber: Int,
    val pagePosition: Int
)