package eu.tintera.time.format

enum class PeriodFormatStyle {
    /** Full text representation. Example: "3 months, 2 days" (v češtině: "3 měsíce, 2 dny") */
    Full,

    /** Abbreviated representation. Example: "3 mos, 2 days" (v češtině: "3 měs., 2 dny") */
    Short,

    /** Ultra compact representation. Example: "3m 2d" (v češtině: "3m 2d") */
    Narrow
}