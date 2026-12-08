package com.permwatch.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "perm_events",
    indices = [
        Index(
            value = ["packageName", "opName", "accessTime", "isRejected"],
            unique = true
        ),
        Index(value = ["accessTime"]),
        Index(value = ["packageName"])
    ]
)
data class PermEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val opName: String,
    val opLabel: String,
    val category: String,
    val accessTime: Long,
    val procState: String,
    val isRejected: Boolean,
    val isRunning: Boolean
)

data class AppPermSummary(
    val packageName: String,
    val appName: String,
    val totalCount: Int,
    val latestTime: Long
)
