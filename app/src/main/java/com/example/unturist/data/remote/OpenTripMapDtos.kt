package com.example.unturist.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class PlaceSummaryDto(
    val xid: String,
    val name: String = "",
    val dist: Double = 0.0,
    val rate: Int = 0,
    val kinds: String = "",
    val point: PointDto
)

@Serializable
data class PointDto(
    val lon : Double,
    val lat: Double
)

@Serializable
data class PlaceDetailDto(
    val xid: String,
    val name: String = "",
    val kinds: String = "",
    val preview: PreviewDto? = null,
    val point: PointDto? = null,
    @SerialName("wikipedia_extracts")
    val wikipediaExtracts: WikipediaExtractsDto? = null
)

@Serializable
data class PreviewDto(
    val source: String? = null
)

@Serializable
data class WikipediaExtractsDto(
    val title: String? = null,
    val text: String? = null
)
