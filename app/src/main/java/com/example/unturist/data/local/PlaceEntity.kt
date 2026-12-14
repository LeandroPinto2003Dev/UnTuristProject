package com.example.unturist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey
    val xid: String,
    val name: String,
    val dist: Double,
    val rate: Int,
    val kinds: String,
    val lat: Double,
    val lon: Double,
    val description: String? = null,
    val imageUrl: String? = null,
    val isBookmarked: Boolean = false,
    val crowdLevel: String = "MODERADO", // CALMO, MODERADO, MOVIMENTADO
    val crowdReportCount: Int = 3,
    val crowdReportHours: Int = 3,
    val userRating: Int = 0 // 1..5
)
