package eu.tintera.time

import js.intl.DurationFormatOptions
import js.intl.DurationFormatStyle

internal actual fun formatOptions(style: DurationFormatStyle): DurationFormatOptions {
    return jsObject {
        this.style = style
    }

}

private inline fun jsObject(init: dynamic.() -> Unit): DurationFormatOptions {
    val o = emptyObject()
    init(o)
    return o
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun emptyObject() = js("{}")