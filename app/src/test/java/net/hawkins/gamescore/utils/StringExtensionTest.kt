package net.hawkins.gamescore.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StringExtensionTest {

    @Test
    fun isNegativeInt() {
        assertTrue("-5".isNegativeInt())
        assertFalse("".isNegativeInt())
        assertFalse("0".isNegativeInt())
        assertFalse("5".isNegativeInt())
        assertFalse(".5".isNegativeInt())
        assertFalse("-.5".isNegativeInt())
        assertFalse("-0".isNegativeInt())
        assertFalse("a".isNegativeInt())
    }

    @Test
    fun trimToNull() {
        assertNull("".trimToNull())
        assertNull(" ".trimToNull())

        assertEquals("a", "a".trimToNull())
        assertEquals("a", " a ".trimToNull())
        assertEquals("a b", " a b ".trimToNull())
    }

    @Test
    fun isValidIntegerInput() {
        assertTrue("".isValidIntegerInput())
        assertTrue("-".isValidIntegerInput())
        assertTrue("-5".isValidIntegerInput())
        assertTrue("-2500".isValidIntegerInput())
        assertTrue("0".isValidIntegerInput())
        assertTrue("123".isValidIntegerInput())
        assertFalse("123-".isValidIntegerInput())
        assertFalse("12.3".isValidIntegerInput())
        assertFalse("-.5".isValidIntegerInput())
        assertFalse("abc".isValidIntegerInput())

        // Non-negative only (allowNegative = false)
        assertTrue("".isValidIntegerInput(allowNegative = false))
        assertTrue("0".isValidIntegerInput(allowNegative = false))
        assertTrue("123".isValidIntegerInput(allowNegative = false))
        assertFalse("-".isValidIntegerInput(allowNegative = false))
        assertFalse("-5".isValidIntegerInput(allowNegative = false))
        assertFalse("-2500".isValidIntegerInput(allowNegative = false))
    }
}