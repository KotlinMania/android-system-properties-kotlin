package io.github.kotlinmania.androidsystemproperties

import io.github.kotlinmania.rustlang.core.ffi.cstr.CStr
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AndroidSystemPropertiesTest {
    @Test
    fun rejectsInteriorNulPropertyNames() {
        assertNull(AndroidSystemProperties.new().get("ro.product\u0000model"))
    }

    @Test
    fun rejectsNonTerminatedCStringNames() {
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf(114, 111)))
    }

    @Test
    fun rejectsTrailingBytesAfterCStringTerminator() {
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf(114, 0, 0)))
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf(114, 0, 111)))
    }

    @Test
    fun rejectsMalformedUtf8CStringNames() {
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf(0xc3.toByte(), 0)))
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf(0xc0.toByte(), 0xaf.toByte(), 0)))
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf(0xed.toByte(), 0xa0.toByte(), 0x80.toByte(), 0)))
    }

    @Test
    fun rejectsEmptyCStringBuffer() {
        assertNull(AndroidSystemProperties.new().getFromCString(byteArrayOf()))
    }

    @Test
    fun missingPropertyDebugFormattingAndDrop() {
        val properties = AndroidSystemProperties.new()
        val missingName = "kotlinmania.androidsystemproperties.missing"
        val missingCStr = CStr.fromBytesWithNul((missingName + "\u0000").encodeToByteArray().map { it.toUByte() }).unwrap()
        assertNull(properties.get(missingName))
        assertNull(properties.getFromCString((missingName + "\u0000").encodeToByteArray()))
        assertNull(properties.getFromCStr(missingCStr))
        assertEquals("AndroidSystemProperties", properties.toString())
        properties.drop()
    }
}
