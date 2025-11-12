import model.*
import extension.*
import java.time.LocalDate
import java.time.LocalDateTime

fun main() {
    println("=== MoodTracker Demo ===\n")

    val user = User(
        id = UserId(1),
        username = "brandon",
        email = "brandon.hoffmann@gmail.com",
        passwordHash = "fkh8g9t9854gt4895t8734",
        registrationDate = LocalDate.now()
    )

    println("User erstellt: ${user.username} (${user.email})")
    println("Acc alter: ${user.accountAge} Tage, Neuer User: ${user.isNewUser}")
    println("Acc aktiv?: ${user.isActive}\n")

    var entry1 = Entry(
        id = EntryId(1),
        userId = user.id,
        title = "Toller Tag",
        content = "Ich hatte heute viel Freizeit!",
        moodRating = 8,
        createdAt = LocalDateTime.now().minusHours(2),      // Beispiel für ältere Zeit
        updatedAt = null,
        tags = setOf("Sport".normalizeTag(), "Freunde".normalizeTag())
    )

    val entry2 = Entry(
        id = EntryId(2),
        userId = user.id,
        title = "Heute war anstrengend",
        content = "Viel Uni u. Arbeit heute",
        moodRating = 3,
        createdAt = LocalDateTime.now().minusDays(1),
        updatedAt = null,
        tags = setOf("Uni".normalizeTag(), "Arbeit".normalizeTag())
    )

    println("Entry erstellt: \"${entry1.title}\"")
    println("Wörter: ${entry1.wordCount}, Stimmung: ${entry1.moodRating} (${entry1.moodRating?.toMoodLevel()?.emoji} ${entry1.moodRating?.toMoodLevel()?.displayName}), Tags: ${entry1.tags}")
    println("Erstellt am: ${entry1.createdAt.toDateTimeString()}\n")

    println("Entry mit schlechter Stimmung: \"${entry2.title}\"")
    println("Wörter: ${entry2.wordCount}, Stimmung: ${entry2.moodRating} (${entry2.moodRating?.toMoodLevel()?.emoji} ${entry2.moodRating?.toMoodLevel()?.displayName}), Tags: ${entry2.tags}\n")

    // Tag-Operationen & Updates
    entry1 = entry1.addTag("  Meditation ").addTag("Sport")   // Duplikat „Sport“ wird ignoriert
    println("Tag hinzugefügt: \"Meditation\"")
    println("Alle Tags: ${entry1.tags.map { it }}\n")

    val entries = listOf(entry1, entry2,
        Entry(
            id = EntryId(3), userId = user.id, title = "Neutral",
            content = "Nichts Besonderes.", moodRating = 6,
            createdAt = LocalDateTime.now().minusDays(2), updatedAt = null, tags = emptySet()
        ),
        Entry(
            id = EntryId(4), userId = user.id, title = "Ohne Stimmung",
            content = "Eintrag ohne Rating.", moodRating = null,
            createdAt = LocalDateTime.now().minusDays(3), updatedAt = null, tags = setOf("sport")
        )
    )

    val average = entries.averageMood()
    val withGoodMood = entries.count { it.hasGoodMood }
    val withSport = entries.entriesWithTag("Sport").size

    println("Durchschnittsstimmung aller Einträge: ${"%.1f".format(average)}")
    println("Einträge mit guter Stimmung (>=7): $withGoodMood von ${entries.size}")
    println("Einträge mit Tags \"Sport\": $withSport\n")

    // MoodLevel-Demo
    println("MoodLevel-Test:")
    listOf(2, 8, 10).forEach { r ->
        val level = r.toMoodLevel()
        println("- Rating $r → ${level.emoji} ${level.displayName}")
    }
}
