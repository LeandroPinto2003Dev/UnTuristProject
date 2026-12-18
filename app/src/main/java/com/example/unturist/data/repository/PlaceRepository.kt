package com.example.unturist.data.repository

import com.example.unturist.BuildConfig
import com.example.unturist.data.local.CrowdReportDao
import com.example.unturist.data.local.CrowdReportEntity
import com.example.unturist.data.local.PlaceDao
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.data.remote.OpenTripMapApi
import com.example.unturist.data.remote.PlaceSummaryDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class PlaceRepository(
    private val api: OpenTripMapApi,
    private val dao: PlaceDao,
    private val crowdReportDao: CrowdReportDao,
    private val clock: () -> Long = System::currentTimeMillis,
    private val currentUserIdProvider: () -> Long = { 0L }
) {
    // Single Source of Truth: a UI observa sempre o Room, nunca a API diretamente
    val allPlaces: Flow<List<PlaceEntity>> = dao.getAllPlaces()
    val bookmarkedPlaces: Flow<List<PlaceEntity>> = dao.getBookmarkedPlaces()

    fun getPlaceById(xid: String): Flow<PlaceEntity?> = dao.getPlaceById(xid)

    suspend fun refreshPlaces(
        lat: Double,
        lon: Double,
        radius: Int = 10000,
        limit: Int = 50
    ): Result<Unit> {
        return try {
            val apiKey = BuildConfig.OPENTRIPMAP_API_KEY
            android.util.Log.d("UnTurist", "refreshPlaces -> lat=$lat, lon=$lon, keyBlank=${apiKey.isBlank()}")

            val response = api.getPlacesByRadius(
                radiusMeters = radius,
                lon = lon,
                lat = lat,
                limit = limit,
                apiKey = apiKey
            )
            android.util.Log.d("UnTurist", "OpenTripMap devolveu ${response.size} locais")

            val entities = response
                .filter { it.name.isNotBlank() }
                .map { it.toEntity() }

            dao.insertPlaces(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            android.util.Log.e("UnTurist", "Erro em refreshPlaces", e)
            Result.failure(e)
        }
    }

    suspend fun fetchCachePlaceDetails(xid: String) {
        try {
            val details = api.getPlaceDetails(xid)
            android.util.Log.d("UnTurist", "Detalhe $xid -> img: ${details.preview?.source}")
            dao.updatePlaceDetails(
                xid = xid,
                description = details.wikipediaExtracts?.text,
                imageUrl = details.preview?.source?.replace("http://", "https://")
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            android.util.Log.e("UnTurist", "Erro detalhe $xid", e)
        }
    }

    suspend fun toggleBookmark(xid: String, currentStatus: Boolean) {
        dao.updateBookmarkStatus(xid = xid, isBookmarked = !currentStatus)
    }

    suspend fun updateUserRating(xid: String, userRating: Int) {
        dao.updateUserRating(xid = xid, userRating = userRating)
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

    private val reportWindowMillis = 3L * 60 * 60 * 1000

    fun getCurrentUserId(): Long = currentUserIdProvider()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeRecentCrowdReports(xid: String): Flow<List<CrowdReportEntity>> =
        flow {
            while (true) {
                emit(clock() - reportWindowMillis)
                delay(60_000L)
            }
        }.flatMapLatest { cutoff ->
            crowdReportDao.observeRecentReports(xid, cutoff)
        }

    suspend fun submitCrowdReport(xid: String, level: String): Boolean {
        val now = clock()
        return crowdReportDao.submitReportOncePerWindow(
            placeXid = xid,
            userId = currentUserIdProvider(),
            level = level,
            nowMillis = now,
            cutoffMillis = now - reportWindowMillis
        )
    }
}