package eu.tintera.time

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

enum class DurationFormatStyle {
    FULL,   // "1 den, 2 hodiny, 35 minut"
    SHORT,  // "1 d., 2 hod., 35 min."
    NARROW, // "1d 2h 35m"
    DIGITAL // "1:02:35" (Speciální režim pro stopky)
}

interface DurationFormat {
    val style: DurationFormatStyle

    val includeDays: Boolean
    val includeHours: Boolean
    val includeMinutes: Boolean
    val includeSeconds: Boolean
    val includeMilliseconds: Boolean
}

internal data class DurationFormatImpl(
    override val style: DurationFormatStyle,
    override val includeDays: Boolean,
    override val includeHours: Boolean,
    override val includeMinutes: Boolean,
    override val includeSeconds: Boolean,
    override val includeMilliseconds: Boolean

) : DurationFormat

class DurationFormatBuilder {
    var style: DurationFormatStyle? = null

    var includeDays: Boolean = false
    var includeHours: Boolean = false
    var includeMinutes: Boolean = false
    var includeSeconds: Boolean = false
    var includeMilliseconds: Boolean = false

    fun full() {
        style = DurationFormatStyle.FULL
        includeDays = true
        includeHours = true
        includeMinutes = true
        includeSeconds = false
        includeMilliseconds = false
    }

    fun short() {
        style = DurationFormatStyle.SHORT
        includeDays = true
        includeHours = true
        includeMinutes = true
        includeSeconds = false
        includeMilliseconds = false
    }

    fun build(): DurationFormat = DurationFormatImpl(
        style = style ?: DurationFormatStyle.FULL,
        includeDays = includeDays,
        includeHours = includeHours,
        includeMinutes = includeMinutes,
        includeSeconds = includeSeconds,
        includeMilliseconds = includeMilliseconds
    )
}


fun Duration.format(
    format: DurationFormat,
    locale: AppLocale? = null
) = formatPrivate(
    duration = this,
    format = format,
    locale = locale
)

fun Duration.format(
    locale: AppLocale? = null,
    block: DurationFormatBuilder.() -> Unit
) = formatPrivate(
    duration = this,
    format = DurationFormatBuilder().apply(block).build(),
    locale = locale
)

private fun formatPrivate(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale? = null
) = when (format.style) {
    DurationFormatStyle.DIGITAL -> digitalFormat(
        duration = duration,
        format = format,
        locale = locale
    )
    else -> formatDuration(
        duration = duration,
        format = format,
        locale = locale
    )
}

private fun digitalFormat(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale? = null
): String {
    return duration.toComponents { days, hours, minutes, seconds, nanoseconds ->
        val millis = nanoseconds / 1_000_000

        val resultParts = mutableListOf<String>()

        // 1. Vyřešíme dny (tvůj geniální nápad s rekurzí do NARROW stylu)
        if (format.includeDays && days > 0) {
            // Zavoláme extension funkci format, kterou knihovna nabízí
            val formattedDays = duration.format(locale) {
                style = DurationFormatStyle.NARROW
                includeDays = true
                includeHours = false
                includeMinutes = false
                includeSeconds = false
                includeMilliseconds = false
            }
            resultParts.add(formattedDays)
        }

        // 2. Vyřešíme časovou (digitální) část
        val timeParts = mutableListOf<String>()

        // Vlajka, která nám říká, zda už musíme vypisovat následující jednotky,
        // protože ta nadřazená už v tom řetězci existuje (např. když jsou hodiny, minuty musí být i nulové)
        var forceInclude = false

        if (format.includeHours) {
            if (hours > 0 || forceInclude) {
                timeParts.add(hours.toString().padStart(2, '0'))
                forceInclude = true
            }
        }

        if (format.includeMinutes) {
            // Minuty vypíšeme, pokud mají hodnotu, nebo pokud už před nimi jsou hodiny,
            // nebo pokud jsou nejvyšší povolenou jednotkou (aby stopky nebyly prázdné)
            if (minutes > 0 || forceInclude || !format.includeHours) {
                timeParts.add(minutes.toString().padStart(2, '0'))
                forceInclude = true
            }
        }

        if (format.includeSeconds) {
            // Sekundy chceme skoro vždy, pokud jsou povolené
            if (seconds > 0 || forceInclude || (!format.includeHours && !format.includeMinutes)) {
                timeParts.add(seconds.toString().padStart(2, '0'))
            }
        }

        // Spojíme časovou část dvojtečkami (např. "02:05:09")
        val timeString = timeParts.joinToString(separator = ":")

        if (timeString.isNotEmpty()) {
            resultParts.add(timeString)
        }

        // 3. Milisekundy se v digitálním formátu lepí na úplný konec přes tečku
        if (format.includeMilliseconds && (millis > 0 || resultParts.isNotEmpty())) {
            val millisString = millis.toString().padStart(3, '0')

            if (resultParts.isNotEmpty() && timeParts.isNotEmpty()) {
                // Pokud máme časovou část, přilepíme milisekundy tečkou k poslednímu prvku (sekundám)
                val lastIdx = resultParts.lastIndex
                resultParts[lastIdx] = "${resultParts[lastIdx]}${getDecimalSeparator(locale)}${millisString}"
            } else {
                // Pokud by byly zapnuté JEN dny a milisekundy (extrémní případ)
                resultParts.add("${millisString}ms")
            }
        }

        // Nakonec dny a digitální zbytek spojíme čárkou (např. "1d, 02:05:09.500")
        resultParts.joinToString(separator = ", ")
    }
}

internal expect fun formatDuration(
    duration: Duration,
    format: DurationFormat,
    locale: AppLocale? = null
): String