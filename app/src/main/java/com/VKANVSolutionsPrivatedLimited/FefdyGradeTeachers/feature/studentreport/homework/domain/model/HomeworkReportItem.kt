package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model

/** What the attachment is, so the UI can open a PDF externally vs preview an image in-app. */
enum class AttachmentType { NONE, PDF, IMAGE }

/** One assigned-homework row in the report list. */
data class HomeworkReportItem(
    val id: Int,
    val standard: String,
    val subject: String,
    val bookType: String,
    val chapter: String,
    val fromDate: String,
    val toDate: String,
    val description: String,
    /** Full (prefixed) URL of the attachment, or "" when there is none. */
    val fileUrl: String,
    val attachment: AttachmentType,
) {
    val hasFile: Boolean get() = attachment != AttachmentType.NONE
}
