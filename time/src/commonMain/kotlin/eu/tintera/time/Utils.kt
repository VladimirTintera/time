package eu.tintera.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun Instant.format(config: DateTimeFormatterConfig) = formatDateTime(
    toLocalDateTime(TimeZone.currentSystemDefault()), config
)