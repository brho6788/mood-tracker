package repository

import kotlinx.coroutines.delay
import model.*
import java.time.LocalDate
import java.time.LocalDateTime

class MoodTrackerRepository {
    private val users = mutableListOf<User>()
    private val entries = mutableListOf<Entry>()

    // gib alle entries von user zurück nach datum
    suspend fun findAllEntries(userId: UserId): List<Entry> {
        delay(100)
        return entries.filter { it.userId == userId }.sortedBy { it.createdAt }
    }

    // Füge eintrag hinzu
    suspend fun addEntry(entry: Entry): Entry {
        delay(80)
        entries.add(entry)
        return entry
    }

    suspend fun findEntryById(entryId: EntryId): Entry? {
        delay(50) // Simuliert Datenbankzugriff
        return entries.firstOrNull { it.id == entryId }
    }
    suspend fun deleteEntry(entryId: EntryId): Boolean {
        delay(70) // Simuliert Datenbankzugriff
        return entries.removeIf { it.id == entryId }
    }

    // Lösche Users und Einträge und initialisiere neue
    fun initializeWithTestData() {
        users.clear();
        entries.clear();

        val u1 = User(
            id = UserId(1),
            username = "brandon",
            email = "brandon@gmail.com",
            passwordHash = "gf463gf563gt76f455",
            registrationDate = LocalDate.now()
        )
        users += u1

        // Einträge
        val now = LocalDateTime.now()
        val seed = listOf(
            Triple("Guter tag", "Mein tag war gut!", 8),
            Triple("Müde", "Lange Nacht", 4),
            Triple("Aufgeregt", "Ich bin aufgeregt!", 9),
            Triple("Langweile", "Nichts besonderes.", null),
            Triple("Laufen", "Spazieren gehen.", 6),
            Triple("Gym", "Heute war ich trainieren.", 7),
            Triple("Konzentriert", "Viel gearbeitet.", 5),
            Triple("Stress", "Deadline endet bald.", 3),
        )

        // Füge aus triple die Einträge hinzu
        seed.forEachIndexed { i, (title, content, rating) ->    // Spread
            entries += Entry(
                id = EntryId(i + 1L),
                userId = u1.id,
                title = title,
                content = content,
                moodRating = rating,
                createdAt = now.minusDays((7 - i).toLong()),
                updatedAt = null,
                tags = emptySet()
            )
        }
    }
}
