package eu.tintera.time.core.context

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

context(timeZone: TimeZone)
fun Instant.toLocalDateTime(): LocalDateTime = toLocalDateTime(timeZone)