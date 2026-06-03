package eu.tintera.time.format


class DurationFormat internal constructor(
    internal val block: DurationFormatScope.() -> Unit = DurationFormatScope.defaultConfig
) {
    companion object {
        operator fun invoke(
            block: DurationFormatScope.() -> Unit = DurationFormatScope.defaultConfig
        ): DurationFormat = DurationFormat(block)
    }
}
