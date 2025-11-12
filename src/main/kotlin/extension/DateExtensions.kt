package extension

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

fun LocalDate.isToday(): Boolean = this == LocalDate.now()

fun LocalDate.isInPast(): Boolean = this < LocalDate.now()

fun LocalDate.daysSince(): Long = ChronoUnit.DAYS.between(this, LocalDate.now())

private val DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val DATETIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

fun LocalDateTime.toDateString(): String = this.toLocalDate().format(DATE_FMT)

fun LocalDateTime.toDateTimeString(): String = this.format(DATETIME_FMT)
