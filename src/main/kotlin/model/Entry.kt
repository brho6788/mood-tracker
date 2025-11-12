package model

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.jvm.JvmInline
import extension.normalizeTag

@JvmInline
value class EntryId(val value: Long)

data class Entry(
    val id: EntryId,
    val userId: UserId,
    val title: String,
    val content: String,
    val moodRating: Int?,                 // 1..10 oder null
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?,        // null = nie editiert
    val tags: Set<String>
) { // funktionen der data class
    val wordCount: Int
        get() = content.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size

    val hasGoodMood: Boolean
        get() = (moodRating ?: 0) >= 7

    val hasPoorMood: Boolean
        get() = (moodRating ?: 11) <= 3

    val isEdited: Boolean
        get() = updatedAt != null

    val createdDate: LocalDate
        get() = createdAt.toLocalDate()

    fun updateContent(newContent: String): Entry =
        copy(content = newContent, updatedAt = LocalDateTime.now())

    fun updateMood(newRating: Int): Entry {
        require(newRating in 1..10) { "Mood rating must be between 1 and 10" }
        return copy(moodRating = newRating, updatedAt = LocalDateTime.now())
    }

    fun addTag(tag: String): Entry {
        val norm = tag.normalizeTag()
        return if (norm.isEmpty() || norm in tags) this else copy(tags = tags + norm)
    }

    fun removeTag(tag: String): Entry {
        val norm = tag.normalizeTag()
        return if (norm !in tags) this else copy(tags = tags - norm)
    }
}
