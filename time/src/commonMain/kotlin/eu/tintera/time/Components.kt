package eu.tintera.time


/**
 * Defines the formatting style for the year component.
 */
enum class YearFormat(internal val pattern: String) {
    /** 2025 */
    FourDigits("yyyy"),
    /** 25 */
    TwoDigits("yy")
}

/**
 * Defines the formatting style for the month component.
 */
enum class MonthFormat(internal val pattern: String) {
    /** Full name of the month (e.g., January) */
    FullName("MMMM"),
    /** Abbreviated name of the month (e.g., Jan) */
    ShortName("MMM"),
    /** Month number with leading zero (e.g., 01) */
    PaddedNumber("MM"),
    /** Month number without leading zero (e.g., 1) */
    Number("M")
}

/**
 * Defines the formatting style for the day of the month component.
 */
enum class DayFormat(internal val pattern: String) {
    /** Day number with leading zero (e.g., 04) */
    Padded("dd"),
    /** Day number without leading zero (e.g., 4) */
    Normal("d")
}

/**
 * Defines the formatting style for the day of the week component.
 */
enum class WeekDayFormat(internal val pattern: String) {
    /** Full name of the day (e.g., Monday) */
    FullName("EEEE"),
    /** Abbreviated name of the day (e.g., Mon) */
    ShortName("E")
}

/**
 * Defines the formatting style for the hour component.
 */
enum class HourFormat(internal val pattern: String) {
    /** Hour in 12 or 24-hour format depending on system settings (e.g., 15 or 3) */
    Auto("jj"),
    /** Hour in 12 or 24-hour format with leading zero depending on system settings (e.g., 15 or 03) */
    AutoPadded("jj"),
    /** Hour in 24-hour format (e.g., 03, 15) */
    Military24("HH"),   // 15
    /** Hour in 12-hour format (e.g., 3) */
    AmPm12("h")
}

/**
 * Defines the formatting style for the minute component.
 */
enum class MinuteFormat(internal val pattern: String) {
    /** Minute with leading zero (e.g., 05) */
    Padded("mm"),
    /** Minute without leading zero (e.g., 5) */
    Normal("m")
}