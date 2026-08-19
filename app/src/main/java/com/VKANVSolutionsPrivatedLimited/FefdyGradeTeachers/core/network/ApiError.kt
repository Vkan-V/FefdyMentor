package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network

import com.google.gson.annotations.SerializedName

/**
 * Best-effort shape of a server error body. Every field is nullable because a failing
 * endpoint may return an empty body, HTML, or an unrelated payload. Parsing is guarded.
 */
data class ApiError(
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("code") val code: Int? = null,
)
