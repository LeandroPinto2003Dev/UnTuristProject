package com.example.unturist.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "crowd_reports",
    foreignKeys = [
        ForeignKey(
            entity = PlaceEntity::class,
            parentColumns = ["xid"],
            childColumns = ["placeXid"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("placeXid"), Index("timestampMillis")]
)
data class CrowdReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val placeXid: String,
    val level: String,
    val timestampMillis: Long,
    val isCurrentUser: Boolean = false
)
