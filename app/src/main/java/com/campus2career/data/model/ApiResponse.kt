package com.campus2career.data.model

data class ApiResponse<T>(
    val data: T? = null,
    val error: String? = null,
    val success: Boolean = false,
)

data class PaginatedResponse<T>(
    val data: List<T> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val perPage: Int = 12,
    val totalPages: Int = 0,
)

data class ApplicationStats(
    val total: Int = 0,
    val pending: Int = 0,
    val reviewed: Int = 0,
    val shortlisted: Int = 0,
    val accepted: Int = 0,
    val rejected: Int = 0,
)
