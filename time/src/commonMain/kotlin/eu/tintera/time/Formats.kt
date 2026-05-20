package eu.tintera.time

// DATUM
enum class YearFormat(val pattern: String) {
    FourDigits("yyyy"), // 2025
    TwoDigits("yy")     // 25
}

enum class MonthFormat(val pattern: String) {
    FullName("MMMM"),   // duben
    ShortName("MMM"),   // dub
    PaddedNumber("MM"), // 04
    Number("M")         // 4
}

enum class DayFormat(val pattern: String) {
    Padded("dd"),       // 04
    Normal("d")         // 4
}

enum class WeekDayFormat(val pattern: String) {
    FullName("EEEE"),   // pondělí
    ShortName("E")      // po
}

// ČAS
enum class HourFormat(val pattern: String) {
    Auto("jj"),         // 15 nebo 3 (podle OS)
    AutoPadded("jj"),   // 15 nebo 03
    Military24("HH"),   // 15
    AmPm12("h")         // 3
}

enum class MinuteFormat(val pattern: String) {
    Padded("mm"),       // 05
    Normal("m")         // 5
}