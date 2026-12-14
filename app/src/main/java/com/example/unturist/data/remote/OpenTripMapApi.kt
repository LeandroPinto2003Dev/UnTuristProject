package com.example.unturist.data.remote

import com.example.unturist.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface OpenTripMapApi {

    @GET("0.1/en/places/radius")
    suspend fun getPlacesByRadius(
        @Query("radius") radiusMeters: Int = 10000,
        @Query("lon") lon: Double,
        @Query("lat") lat: Double,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("apikey") apiKey: String = BuildConfig.OPENTRIPMAP_API_KEY
    ): List<PlaceSummaryDto>

    @GET("0.1/en/places/xid/{xid}")
    suspend fun getPlaceDetails(
        @Path("xid") xid: String,
        @Query("apikey") apiKey: String = BuildConfig.OPENTRIPMAP_API_KEY
    ): PlaceDetailDto
}
