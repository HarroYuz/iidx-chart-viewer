package com.harroyuz.iidxchartviewer.domain.sync

internal enum class DataSyncTarget {
    FULL,
    TEXTAGE,
    BJM_MUSIC,
    BJM_SCORES,
}

internal data class DataSyncProgress(
    val stage: String,
    val fraction: Float? = null,
    val count: String? = null,
    val detail: String? = null,
)
