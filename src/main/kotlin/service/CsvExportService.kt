package service

import extension.toCsvLine
import kotlinx.coroutines.runBlocking
import model.UserId
import repository.MoodTrackerRepository

class CsvExportService(private val repository: MoodTrackerRepository) {

    fun exportEntriesToCsvSequence(userId: UserId): Sequence<String> = sequence {
        // Header, yield damit sie erst bei gebrauch übergeben werden
        yield("id,userId,createdAt,title,content,moodRating")

        // runBlocking weil findAllEntries suspend (async) ist
        val entries = runBlocking { repository.findAllEntries(userId) }

        // entries in sequence von yields umwandeln
        yieldAll(entries.asSequence().map { it.toCsvLine() })
    }
}
