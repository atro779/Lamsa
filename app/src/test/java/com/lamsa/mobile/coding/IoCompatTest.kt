package com.lamsa.mobile.coding

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream

class IoCompatTest {
    @Test fun readsNoMoreThanTheRequestedByteLimit() {
        val input = ByteArrayInputStream("012345".toByteArray())
        assertArrayEquals("012".toByteArray(), input.readUpTo(3))
        assertArrayEquals("345".toByteArray(), input.readUpTo(3))
    }

    @Test fun returnsAvailableBytesWhenStreamEndsEarly() {
        assertArrayEquals("short".toByteArray(), ByteArrayInputStream("short".toByteArray()).readUpTo(20))
    }

    @Test fun rejectsNegativeLimitsAndAcceptsZero() {
        val input = ByteArrayInputStream("data".toByteArray())
        assertArrayEquals(ByteArray(0), input.readUpTo(0))
        assertThrows(IllegalArgumentException::class.java) { input.readUpTo(-1) }
    }

    @Test fun cappedReadDrainsTheWholeStreamButKeepsOnlyTheLimit() {
        val input = ByteArrayInputStream("012345".toByteArray())
        val result = input.drainCapped(3)

        assertArrayEquals("012".toByteArray(), result.bytes)
        org.junit.Assert.assertTrue(result.truncated)
        org.junit.Assert.assertEquals(-1, input.read())
    }
}
