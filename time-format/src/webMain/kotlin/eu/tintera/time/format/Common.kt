package eu.tintera.time.format

import kotlin.js.JsAny
import kotlin.js.js

internal fun <T : JsAny> jsObject(): T = js("({})")

internal fun <T : JsAny> jsObject(block: T.() -> Unit): T = jsObject<T>().apply(block)