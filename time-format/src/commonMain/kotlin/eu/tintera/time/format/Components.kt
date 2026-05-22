package eu.tintera.time.format


/**
 * Defines the formatting style for the year component.
 *
 * Each style corresponds to a specific pattern for representing the year.
 */
enum class YearFormat(internal val pattern: String) {
    /**
     * Four-digit representation of the year.
     *
     * Example: 2026
     */
    FOUR_DIGITS("yyyy"),

    /**
     * Two-digit representation of the year.
     *
     * Example: 25
     */
    TWO_DIGITS("yy")
}

/**
 * Defines the formatting style for the month component.
 *
 * Each style corresponds to a specific pattern for representing the month.
 */
enum class MonthFormat(internal val pattern: String) {
    /**
     * Full name of the month.
     *
     * Example: January
     */
    FULL_NAME("MMMM"),

    /**
     * Abbreviated name of the month.
     *
     * Example: Jan
     */
    SHORT_NAME("MMM"),

    /**
     * Month number with a leading zero.
     *
     * Example: 01
     */
    NUMBER_PADDED("MM"),

    /**
     * Month number without a leading zero.
     *
     * Example: 1
     */
    NUMBER("M")
}

/**
 * Defines the formatting style for the day of the month component.
 *
 * Each style corresponds to a specific pattern for representing the day.
 */
enum class DayFormat(internal val pattern: String) {
    /**
     * Day number with a leading zero.
     *
     * Example: 04
     */
    NUMERIC_PADDED("dd"),

    /**
     * Day number without a leading zero.
     *
     * Example: 4
     */
    NUMERIC("d")
}

/**
 * Defines the formatting style for the day of the week component.
 *
 * Each style corresponds to a specific pattern for representing the day of the week.
 */
enum class WeekDayFormat(internal val pattern: String) {
    /**
     * Full name of the day.
     *
     * Example: Monday
     */
    FULL_NAME("EEEE"),

    /**
     * Abbreviated name of the day.
     *
     * Example: Mon
     */
    SHORT_NAME("E")
}

/**
 * Defines the formatting style for the hour component.
 *
 * Each style corresponds to a specific pattern for representing the hour.
 */
enum class HourFormat(internal val pattern: String) {
    /**
     * 12 or 24-hour format depending on system settings, without a leading zero.
     * CLDR: "j" (e.g., 3 or 15)
     */
    AUTO("j"),

    /**
     * 12 or 24-hour format depending on system settings, with a leading zero.
     * CLDR: "jj" (e.g., 03 or 15)
     */
    AUTO_PADDED("jj"),

    /**
     * Explicit 24-hour format, without a leading zero.
     * CLDR: "H" (e.g., 3 or 15)
     */
    NUMERIC_24_H("H"),

    /**
     * Explicit 24-hour format, with a leading zero.
     * CLDR: "HH" (e.g., 03 or 15)
     */
    NUMERIC_24_H_PADDED("HH"),

    /**
     * Explicit 12-hour format, without a leading zero.
     * CLDR: "h" (e.g., 3 AM)
     */
    NUMERIC_12_H("h"),

    /**
     * Explicit 12-hour format, with a leading zero.
     * CLDR: "hh" (e.g., 03 AM)
     */
    NUMERIC_12_H_PADDED("hh"),
}

enum class DayPeriodStyle {

    /** * Vynutí zobrazení AM/PM markeru (a tím pádem přepne hodiny do 12h režimu).
     */
    REQUIRED,

    /** * Vynutí skrytí AM/PM markeru (pokud to daná platforma v daném locale dovolí).
     */
    NONE
}

/**
 * Defines the formatting style for the minute component.
 *
 * Each style corresponds to a specific pattern for representing the minute.
 */
enum class MinuteFormat(internal val pattern: String) {
    /**
     * Minute with a leading zero.
     *
     * Example: 05
     */
    NUMERIC_PADDED("mm"),

    /**
     * Minute without a leading zero.
     *
     * Example: 5
     */
    NUMERIC("m")
}

/**
 * Defines the formatting style for the second component.
 *
 * Each style corresponds to a specific pattern for representing the second.
 */
enum class SecondFormat(internal val pattern: String) {
    /**
     * Second with a leading zero.
     *
     * Example: 09
     */
    NUMERIC_PADDED("ss"),

    /**
     * Second without a leading zero.
     *
     * Example: 9
     */
    NUMERIC("s")
}

/**
 * Defines the precision for the fractional seconds component (e.g., milliseconds).
 *
 * Each style specifies the number of decimal digits to display after the seconds.
 */
enum class FractionalSecondFormat(internal val pattern: String, internal val digits: Int) {
    /**
     * Display fractional seconds with three-digit precision (milliseconds).
     *
     * Example: .123
     */
    THREE_DIGITS("SSS", 3),

    /**
     * Display fractional seconds with two-digit precision.
     *
     * Example: .12
     */
    TWO_DIGITS("SS", 2),

    /**
     * Display fractional seconds with one-digit precision.
     *
     * Example: .1
     */
    ONE_DIGIT("S", 1)
}
