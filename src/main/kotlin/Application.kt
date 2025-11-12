import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.html.*
import io.ktor.server.http.content.*
import io.ktor.http.*
import kotlinx.html.*
import org.slf4j.event.Level

import model.*
import repository.MoodTrackerRepository
import java.time.LocalDateTime

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(CallLogging) { level = Level.INFO }
        configureRouting()
    }.start(wait = true)
}

fun Application.configureRouting() {
    val repository = MoodTrackerRepository().apply { initializeWithTestData() }

    routing {

        staticResources("/static", "static")

        // Homepage
        get("/") {
            val userId = UserId(1)
            val entries = repository.findAllEntries(userId) // suspend
            call.respondHtml(HttpStatusCode.OK) {
                head {
                    title { +"MoodTracker" }
                    link(rel = "stylesheet", href = "/static/styles.css", type = "text/css")
                }

                body {
                    h1 { +"MoodTracker - Meine Einträge" }

                    // Alle Einträge
                    section {
                        h2 { +"Meine Einträge" }
                        if (entries.isEmpty()) {
                            p { +"Noch keine Einträge." }
                        } else {
                            entries.forEach { entryCard(it) }
                        }
                    }


                    // Formular
                    section {
                        h2 { +"Neuer Eintrag" }
                        form(action = "/entries", method = FormMethod.post) {
                            label {
                                +"Titel:"
                                input(type = InputType.text, name = "title") {
                                    placeholder = "Titel eingeben"; required = true
                                }
                            }
                            label {
                                +"Inhalt:"
                                textArea {
                                    name = "content"
                                    placeholder = "Deine Gedanken…"
                                    required = true
                                }
                            }
                            label {
                                +"Stimmung (1-10):"
                                input(type = InputType.number, name = "moodRating") {
                                    placeholder = "Optional"; min = "1"; max = "10"
                                }
                            }
                            button(type = ButtonType.submit) { +"Eintrag erstellen" }
                        }
                    }
                }
            }
        }

        // Eintrag erstellen
        post("/entries") {
            val params = call.receiveParameters()
            val title = params["title"]?.trim().orEmpty()
            val content = params["content"]?.trim().orEmpty()
            val mood = params["moodRating"]?.trim()?.takeIf { it.isNotEmpty() }?.toIntOrNull()

            val valid = title.isNotEmpty() &&
                    content.isNotEmpty() &&
                    (mood == null || mood in 1..10)

            if (!valid) {
                return@post call.respondHtml(HttpStatusCode.BadRequest) {
                    head { title { +"Fehler" } }
                    body {
                        h1 { +"Ungültige Eingaben" }
                        p { +"Titel/Content dürfen nicht leer sein, Mood 1–10 (optional)." }
                        p { a(href = "/") { +"← Zurück" } }
                    }
                }
            }

            val entry = Entry(
                id = EntryId(System.currentTimeMillis()),
                userId = UserId(1),
                title = title,
                content = content,
                moodRating = mood,
                createdAt = LocalDateTime.now(),
                updatedAt = null,
                tags = emptySet()
            )
            repository.addEntry(entry)
            call.respondRedirect("/")
        }

        // Detail
        get("/entries/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@get call.respondHtml(HttpStatusCode.BadRequest) {
                    body { p { +"Ungültige ID"; a(href = "/") { +"Zurück" } } }
                }

            val entry = repository.findEntryById(EntryId(id))
            if (entry == null) {
                return@get call.respondHtml(HttpStatusCode.NotFound) {
                    body {
                        p { +"Eintrag nicht gefunden"
                            a(href = "/") { +"Zurück" }
                        }
                    }
                }
            }

            call.respondHtml(HttpStatusCode.OK) {
                head {
                    title { +entry.title }
                    link(rel = "stylesheet", href = "/static/styles.css", type = "text/css")
                }
                body {
                    h1 { +"Eintrag" }
                    article {
                        h2 { +entry.title }
                        p { +entry.content }
                        p {
                            +"Mood: "
                            +(entry.moodRating?.let { "$it/10 ${it.toEmoji()}" } ?: "Kein Rating")
                        }
                        p { +"Mood Level: ${entry.moodRating?.let { toLevelLabel(it) } ?: "—"}" }
                        p { +"Erstellt: ${entry.createdAt}" }
                        p { +"Aktualisiert: ${entry.updatedAt ?: "—"}" }
                        p { +"Wortanzahl: ${entry.content.trim().split(Regex("\\s+")).count()}" }

                        p { a(href = "/") { +"Zurück" } }
                        form(action = "/entries/${entry.id.value}/delete", method = FormMethod.post) {
                            style = "display: inline;"
                            button(type = ButtonType.submit) { +"Löschen" }
                        }
                    }
                }
            }
        }

        // Löschen
        post("/entries/{id}/delete") {
            val id = call.parameters["id"]?.toLongOrNull()
            if (id != null) {
                repository.deleteEntry(EntryId(id))
            }
            call.respondRedirect("/")
        }
    }
}


// HILFSFUNKTIONEN
fun FlowContent.entryCard(entry: Entry) {
    article {
        h3 { +"[Entry ${entry.id.value}: ${entry.title}]" }
        p { "${+entry.content.take(100)} ${if (entry.content.length > 100) "..." else ""}" }
        p {
            if (entry.moodRating != null) {
                +"${entry.moodRating.toEmoji()} ${entry.moodRating}/10 | ${entry.createdAt.toLocalDate()}"
            } else {
                +"Kein Rating | ${entry.createdAt.toLocalDate()}"
            }
        }
        a(href = "/entries/${entry.id.value}") { +"Details" }
        +" "
        form(action = "/entries/${entry.id.value}/delete", method = FormMethod.post) {
            style = "display: inline;"
            button(type = ButtonType.submit) { +"Löschen" }
        }
    }
}

fun Int.toEmoji(): String = when (this) {
    in 1..3 -> "😢"
    in 4..5 -> "😐"
    in 6..7 -> "🙂"
    in 8..9 -> "😊"
    10 -> "🤩"
    else -> "❓"
}

fun toLevelLabel(r: Int): String = when (r) {
    in 1..2 -> "VERY_BAD"
    in 3..4 -> "BAD"
    in 5..6 -> "NEUTRAL"
    in 7..8 -> "GOOD"
    in 9..10 -> "VERY_GOOD"
    else -> "UNKNOWN"
}
