package extension

import model.Entry

fun List<Entry>.entriesWithMood(): List<Entry> =
    filter { it.moodRating != null }

// Gibt durchschnitts-mood zurück
fun List<Entry>.averageMood(): Double {
    val ratings = mapNotNull { it.moodRating }  // Map über alle die nicht null sind
    return if (ratings.isEmpty()) 0.0 else ratings.average()
}

fun List<Entry>.entriesWithTag(tag: String): List<Entry> {
    val normalTag = tag.normalizeTag()
    return filter { e -> e.tags.any { it.equals(normalTag, ignoreCase = true) } }  // Gibt alle entirs mit bestimmtem Tag zurück - Hier von KI helfen lassen
}
