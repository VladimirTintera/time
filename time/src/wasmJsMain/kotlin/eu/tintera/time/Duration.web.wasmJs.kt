package eu.tintera.time

import js.intl.DurationFormatOptions
import js.intl.DurationFormatStyle

internal actual fun formatOptions(style: DurationFormatStyle): DurationFormatOptions {
    return jsObject(style)
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun jsObject(styleOpt: DurationFormatStyle): DurationFormatOptions = js(
    """
    {
        const opts = {};
        opts.style = styleOpt;
        return opts;
    }
"""
)