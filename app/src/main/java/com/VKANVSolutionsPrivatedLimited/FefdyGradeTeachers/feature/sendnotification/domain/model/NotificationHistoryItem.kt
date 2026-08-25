package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model

/** What the attachment is, so the UI can open a PDF externally vs preview an image in-app. */
enum class AttachmentType { NONE, PDF, IMAGE }

/** One recipient's read state for a sent notification. */
data class StudentRead(
    val name: String,
    val isRead: Boolean,
)

/** One notification the teacher has sent, with per-student read receipts. */
data class NotificationHistoryItem(
    val id: Int,
    val standard: String,
    val title: String,
    val message: String,
    /** Full (prefixed) URL of the attachment, or "" when there is none. */
    val attachmentUrl: String,
    val attachmentName: String,
    val attachment: AttachmentType,
    /** Server-formatted display time, shown as-is. */
    val sentAt: String,
    val students: List<StudentRead>,
) {
    val hasAttachment: Boolean get() = attachment != AttachmentType.NONE
    val totalCount: Int get() = students.size
    val readCount: Int get() = students.count { it.isRead }
    val unreadCount: Int get() = totalCount - readCount

    /** Whether this notification still has anyone pending — drives the "Unread pending" filter. */
    val hasUnread: Boolean get() = unreadCount > 0
}

enum class NotificationHistoryFilter {
    ALL,
    UNREAD_PENDING,
    ;

    fun matches(item: NotificationHistoryItem): Boolean = when (this) {
        ALL -> true
        UNREAD_PENDING -> item.hasUnread
    }
}
