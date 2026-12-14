package com.example.unturist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    @Query("SELECT * FROM places ORDER BY rate ASC, dist ASC")
    fun getAllPlaces(): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE isBookmarked = 1 ORDER BY name ASC")
    fun getBookmarkedPlaces(): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE xid = :xid")
    fun getPlaceById(xid: String): Flow<PlaceEntity?>

    // IGNORE evita apagar isBookmarked ou description se o local já existir em cache
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaces(places: List<PlaceEntity>)

    @Query("UPDATE places SET description = :description, imageUrl = :imageUrl WHERE xid = :xid")
    suspend fun updatePlaceDetails(xid: String, description: String?, imageUrl: String?)

    @Query("UPDATE places SET isBookmarked = :isBookmarked WHERE xid = :xid")
    suspend fun updateBookmarkStatus(xid: String, isBookmarked: Boolean)

    @Query("UPDATE places SET crowdLevel = :crowdLevel, crowdReportCount = crowdReportCount + 1 WHERE xid = :xid")
    suspend fun addCrowdReport(xid: String, crowdLevel: String)

    @Query("UPDATE places SET userRating = :userRating WHERE xid = :xid")
    suspend fun updateUserRating(xid: String, userRating: Int)
}
