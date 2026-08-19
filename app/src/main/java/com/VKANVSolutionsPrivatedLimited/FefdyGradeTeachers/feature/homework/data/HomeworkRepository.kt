package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.HomeworkDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.mapper.toHwChapters
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.mapper.toHwStandards
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeworkRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: HomeworkApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    suspend fun getDropdown(): NetworkResult<List<HwStandard>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.HOMEWORK_DROPDOWN, HomeworkDropdownResponseDto::class.java)
            return NetworkResult.Success(dto.standardList.toHwStandards())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getDropdown(token, userId) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.standardList.toHwStandards())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<HwStandard>>)
        }
    }

    suspend fun getChapters(
        standardId: Int,
        subjectId: Int,
        bookTypeId: Int,
    ): NetworkResult<List<HwChapter>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.CHAPTER_LIST, ChapterListResponseDto::class.java)
            return NetworkResult.Success(dto.chaptersList.toHwChapters())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val request = ChapterListRequestDto(
            accessToken = token,
            standardId = standardId,
            userId = userId,
            subjectId = subjectId,
            bookTypeId = bookTypeId,
        )
        val result = apiCaller.commonApiCall { api.getChapters(request) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.chaptersList.toHwChapters())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<HwChapter>>)
        }
    }

    /** Assigns homework as multipart. [imageUri] is the optional single attachment. */
    suspend fun submitHomework(
        standardId: Int,
        subjectId: Int,
        bookTypeId: Int,
        chapterId: Int,
        description: String,
        submissionDate: LocalDate,
        isMandatory: Boolean,
        imageUri: Uri?,
    ): NetworkResult<Unit> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            return NetworkResult.Success(Unit)
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val fields = mapOf(
            "accesstoken" to token.toTextPart(),
            "userid" to userId.toString().toTextPart(),
            "standard_id" to standardId.toString().toTextPart(),
            "subject_id" to subjectId.toString().toTextPart(),
            "book_type_id" to bookTypeId.toString().toTextPart(),
            "chapter_id" to chapterId.toString().toTextPart(),
            "description" to description.toTextPart(),
            "submission_date" to submissionDate.format(API_DATE).toTextPart(),
            "is_mandatory" to (if (isMandatory) "1" else "0").toTextPart(),
        )
        val imagePart = imageUri?.let { buildImagePart(it) }

        val result = apiCaller.commonApiCall { api.submitHomework(fields, imagePart) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<Unit>)
        }
    }

    private fun String.toTextPart(): RequestBody =
        toRequestBody("text/plain".toMediaTypeOrNull())

    /** Reads the content Uri into a multipart part named "homeWork_uploads". */
    private fun buildImagePart(uri: Uri): MultipartBody.Part? = runCatching {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val fileName = displayName(uri) ?: "homework"
        val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
        MultipartBody.Part.createFormData("homeWork_uploads", fileName, body)
    }.getOrNull()

    private fun displayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull()

    private companion object {
        val API_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH)
    }
}
