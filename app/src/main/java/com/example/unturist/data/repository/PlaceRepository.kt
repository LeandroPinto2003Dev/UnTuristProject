package com.example.unturist.data.repository

import androidx.room.Dao
import com.example.unturist.BuildConfig
import com.example.unturist.data.local.PlaceDao
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.data.remote.OpenTripMapApi
import com.example.unturist.data.remote.PlaceSummaryDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class PlaceRepository(
    private val api: OpenTripMapApi,
    private val dao: PlaceDao
) {
    // Single Source of Truth: a UI observa sempre o Room, nunca a API diretamente
    val allPlaces: Flow<List<PlaceEntity>> = dao.getAllPlaces()
    val bookmarkedPlaces: Flow<List<PlaceEntity>> = dao.getBookmarkedPlaces()

    suspend fun refreshPlaces(
        lat: Double,
        lon: Double,
        radius: Int = 10000,
        limit: Int = 50
    ): Result<Unit> {
        return try {
            val response = api.getPlacesByRadius(
                radiusMeters = radius,
                lon = lon,
                lat = lat,
                limit = limit,
                apiKey = BuildConfig.OPENTRIPMAP_API_KEY
            )

            val entities = response
                .filter { it.name.isNotBlank() }
                .map { it.toEntity() }

            dao.insertPlaces(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw  e
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(xid: String, currentStatus: Boolean) {
        dao.updateBookmarkStatus(xid = xid, isBookmarked = !currentStatus)
    }

    private fun PlaceSummaryDto.toEntity() = PlaceEntity(
        xid = xid,
        name = name.trim(),
        dist = dist,
        rate = rate,
        kinds = kinds,
        lat = point.lat,
        lon = point.lon
    )
}