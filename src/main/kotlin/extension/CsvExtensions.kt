package extension

import model.Entry
import model.EntryId
import model.UserId
import java.time.LocalDateTime

// Erstellt CSv lines aus Entry (Macht aus allem ein gemeinsammen String)
fun Entry.toCsvLine(): String = listOf(
    id.value.toString(),
    userId.value.toString(),
    createdAt.toString(),
    title,
    content,
    moodRating?.toString() ?: "" // leeres Feld bei null
).joinToString(",")

// Entry aus CSV machen
fun String.parseEntryFromCsv(targetUserId: UserId): Entry {
    val parts = this.split(",")
    require(parts.size >= 6) { "CSV lines müssen mind. 6 Felder haben!" }

    // Die CSV in einzelne Strings aufteilen und casten
    val id = parts[0].toLong()
    // parts[1] = userId (ignoriert, import immer für targetUserId)
    val createdAt = LocalDateTime.parse(parts[2])
    val title = parts[3]
    val content = parts[4]
    val moodRating = parts[5].toIntOrNull()

    // Fertiges geparstes Entry zurückgeben.
    return Entry(
        id = EntryId(id),
        userId = targetUserId,
        title = title,
        content = content,
        moodRating = moodRating,
        createdAt = createdAt,
        updatedAt = null,
        tags = emptySet()
    )
}
