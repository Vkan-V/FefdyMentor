package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.NotificationDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.NotificationHistoryResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.mapper.toNotificationHistoryItems
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.mapper.toSendStandards
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.RecipientMode
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.SendStandard
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SendNotificationRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: SendNotificationApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    suspend fun getDropdown(): NetworkResult<List<SendStandard>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.NOTIFICATION_DROPDOWN, NotificationDropdownResponseDto::class.java)
            return NetworkResult.Success(dto.standardList.toSendStandards())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getDropdown(token, userId) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.standardList.toSendStandards())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<SendStandard>>)
        }
    }

    /** [month] is 1-12 (January = 1); the server infers the year on its own. */
    suspend fun getHistory(month: Int): NetworkResult<List<NotificationHistoryItem>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.NOTIFICATION_HISTORY, NotificationHistoryResponseDto::class.java)
            return NetworkResult.Success(dto.notificationHistory.toNotificationHistoryItems())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getHistory(token, userId, month) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.notificationHistory.toNotificationHistoryItems())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<NotificationHistoryItem>>)
        }
    }

    /**
     * Sends the notification as multipart.
     *
     * @param standardId always sent — a teacher notifies one class at a time, for both types.
     * @param mode the EFFECTIVE recipient mode (already collapsed by the ViewModel); its
     *        [RecipientMode.apiType] goes out as the `type` field (0 = All, 1 = Specific).
     * @param studentIds empty for [RecipientMode.ALL] — `student_ids` is still sent, as "[]",
     *        and the server expands it from `standard_id`.
     * @param imageUri optional single attachment.
     */
    suspend fun sendNotification(
        standardId: Int,
        mode: RecipientMode,
        studentIds: List<Int>,
        title: String,
        message: String,
        imageUri: Uri?,
    ): NetworkResult<Unit> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            return NetworkResult.Success(Unit)
        }

        val token = preferences.authToken()
        if (token.isNullOrBlank()) return NetworkResult.Unauthorized

        val fields = mapOf(
            "accesstoken" to token.toTextPart(),
            // Always sent: a teacher notifies exactly one class, for both types.
            "standard_id" to standardId.toString().toTextPart(),
            // 0 = All Students, 1 = Specific Students.
            "type" to mode.apiType.toString().toTextPart(),
            // JSON array string: "[]" for All, otherwise "[12,14]".
            "student_ids[]" to gson.toJson(studentIds).toTextPart(),
            "title" to title.toTextPart(),
            "message" to message.toTextPart(),
        )
        val imagePart = imageUri?.let { buildImagePart(it) }

        val result = apiCaller.commonApiCall { api.send(fields, imagePart) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<Unit>)
        }
    }

    private fun String.toTextPart(): RequestBody =
        toRequestBody("text/plain".toMediaTypeOrNull())

    /** Reads the content Uri into a multipart part named "image"; null-safe on failure. */
    private fun buildImagePart(uri: Uri): MultipartBody.Part? = runCatching {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val fileName = displayName(uri) ?: "attachment"
        val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
        MultipartBody.Part.createFormData("image", fileName, body)
    }.getOrNull()

    private fun displayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}
