package io.github.kotlinmania.androidsystemproperties

import io.github.kotlinmania.rustlang.core.ffi.cstr.CStr
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct

/**
 * An object that can retrieve Android system properties.
 *
 * ## Example
 *
 * ```kotlin
 * val properties = AndroidSystemProperties.new()
 * val value = properties.get("persist.sys.timezone")
 * if (value != null) {
 *     println(value)
 * }
 * ```
 */
class AndroidSystemProperties private constructor() {
    /**
     * Retrieve a system property.
     *
     * Returns `null` if the property name contains an interior NUL byte or the operation fails.
     *
     * ## Example
     *
     * ```kotlin
     * val properties = AndroidSystemProperties.new()
     * val value = properties.get("persist.sys.timezone")
     * if (value != null) {
     *     println(value)
     * }
     * ```
     */
    fun get(name: String): String? {
        val bytesWithNul = ArrayList<UByte>(name.length + 1)
        for (b in name.encodeToByteArray()) {
            bytesWithNul.add(b.toUByte())
        }
        bytesWithNul.add(0u)
        val cname = CStr.fromBytesWithNul(bytesWithNul).ok() ?: return null
        return getFromCStr(cname)
    }

    /**
     * Retrieve a system property whose UTF-8 key has no interior NUL bytes and ends with a single NUL byte.
     *
     * Returns `null` if [cname] is not a valid NUL-terminated UTF-8 C string or the operation fails.
     */
    fun getFromCString(cname: ByteArray): String? {
        val parsed = CStr.fromBytesWithNul(cname.map { it.toUByte() }).ok() ?: return null
        return getFromCStr(parsed)
    }

    internal fun getFromCStr(cname: CStr): String? {
        val name = cname.toStr().ok() ?: return null
        return androidSystemProperty(name)
    }

    /** Releases any native handle resources held by this instance. */
    fun drop() {}

    /** Formats this instance using its debug representation. */
    fun fmtDebug(out: StringBuilder) {
        DebugStruct(out, "AndroidSystemProperties").finish()
    }

    override fun toString(): String = buildString { fmtDebug(this) }

    companion object {
        /** Create an entry point for accessing Android properties. */
        fun new(): AndroidSystemProperties = AndroidSystemProperties()
    }
}

internal expect fun androidSystemProperty(name: String): String?
