package com.lamsa.mobile.coding

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream

class BoundedInputTest {
    @Test fun readsNoMoreThanTheRequestedByteLimit() {
        val input = ByteArrayInputStream("012345".toByteArray())
        assertArrayEquals("012".toByteArray(), input.readAtMost(3))
        assertArrayEquals("345".toByteArray(), input.readAtMost(3))
    }

    @Test fun returnsAvailableBytesWhenStreamEndsEarly() {
        assertArrayEquals("short".toByteArray(), ByteArrayInputStream("short".toByteArray()).readAtMost(20))
    }

    @Test fun rejectsNegativeLimitsAndAcceptsZero() {
        val input = ByteArrayInputStream("data".toByteArray())
        assertArrayEquals(ByteArray(0), input.readAtMost(0))
        assertThrows(IllegalArgumentException::class.java) { input.readAtMost(-1) }
    }
}
