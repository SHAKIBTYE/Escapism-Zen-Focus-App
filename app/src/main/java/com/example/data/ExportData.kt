package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExportData(
    val version: Int = 1,
    val tasks: List<TaskEntity> = emptyList(),
    val sessions: List<SessionEntity> = emptyList(),
    val journals: List<JournalEntity> = emptyList(),
    val settings: EscapismSettings? = null
)
