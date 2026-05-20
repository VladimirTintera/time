package eu.tintera.time

// DATUM
enum class YearFormat(internal val pattern: String) {
    FourDigits("yyyy"), // 2025
    TwoDigits("yy")     // 25
}

enum class MonthFormat(internal val pattern: String) {
    FullName("MMMM"),   // duben
    ShortName("MMM"),   // dub
    PaddedNumber("MM"), // 04
    Number("M")         // 4
}

enum class DayFormat(internal val pattern: String) {
    Padded("dd"),       // 04
    Normal("d")         // 4
}

enum class WeekDayFormat(internal val pattern: String) {
    FullName("EEEE"),   // pondělí
    ShortName("E")      // po
}

// ČAS
enum class HourFormat(internal val pattern: String) {
    Auto("jj"),         // 15 nebo 3 (podle OS)
    AutoPadded("jj"),   // 15 nebo 03
    Military24("HH"),   // 15
    AmPm12("h")         // 3
}

enum class MinuteFormat(internal val pattern: String) {
    Padded("mm"),       // 05
    Normal("m")         // 5
}