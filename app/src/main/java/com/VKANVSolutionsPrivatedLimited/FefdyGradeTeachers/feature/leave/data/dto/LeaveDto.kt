package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto

import com.google.gson.annotations.SerializedName

/** Response for leave/getRequest. */
data class LeaveHistoryResponseDto(
    @SerializedName("leavedetails") val leaveDetails: List<LeaveItemDto>? = null,
)

data class LeaveItemDto(
    @SerializedName("leavetype") val leaveType: String? = null,
    // 0 = Pending, 1 = Approved, 2 = Rejected
    @SerializedName("status") val status: Int? = null,
    @SerializedName("fromdate") val fromDate: String? = null,
    @SerializedName("todate") val toDate: String? = null,
    // Not in the sample response, but shown per-card when the API provides it.
    @SerializedName("reason") val reason: String? = null,
)

/** Request body for leave/sendRequest. */
data class LeaveRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("userid") val userId: Int,
    @SerializedName("leavetype") val leaveType: String,
    @SerializedName("fromdate") val fromDate: String,
    @SerializedName("todate") val toDate: String,
    @SerializedName("reason") val reason: String,
)

/** Response for leave/sendRequest. */
data class LeaveSendResponseDto(
    @SerializedName("message") val message: String? = null,
)
