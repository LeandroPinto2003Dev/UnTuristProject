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
    // Estes Valores são preenchidos quando o utilizador faz swioe do detalhe do local
    val desciption: String? = null,
    val imageUrl: String? = null,
    val isBookmarked: Boolean = false
)