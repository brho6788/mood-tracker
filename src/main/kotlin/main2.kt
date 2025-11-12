import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import model.UserId
import repository.MoodTrackerRepository
import service.CsvExportService
import service.CsvImportService

fun main() = runBlocking {
    val repo = MoodTrackerRepository().also { it.initializeWithTestData() }

    val export = CsvExportService(repo)
    val user1 = UserId(1)

    // Nutzt die Methode von export umeine CSV-liste der Usereinträge zurückzugeben
    val lines = export.exportEntriesToCsvSequence(user1).toList()

    println("------ CSV EXPORT --------")
    lines.take(3).forEach { println(it) }
    println("Gesamtzeilen (inkl. Header): ${lines.size}\n")

    // Import für einen anderen User (z.B. User 2)
    val user2 = UserId(2)
    val importService = CsvImportService(repo)
    println("=== CSV Import Progress ===")

    // Importieren und ausgeben der CSV. collect reagiert auf emit des flows
    importService.importEntriesFlow(lines, user2).collect { p ->
        println("Progress: ${p.processedLines}/${p.totalLines} " +
                "(ok=${p.successfulImports}, fail=${p.failedImports}, " +
                "rate=${"%.0f".format(p.successRate * 100)}%)")
    }
}
