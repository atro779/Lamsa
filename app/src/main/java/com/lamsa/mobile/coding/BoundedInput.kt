package com.lamsa.mobile.coding

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Reads no more than [maxBytes] without relying on the API-33-only `InputStream.readNBytes`. */
internal fun InputStream.readAtMost(maxBytes: Int): ByteArray {
    require(maxBytes >= 0) { "maxBytes must not be negative" }
    if (maxBytes == 0) return ByteArray(0)

    val buffer = ByteArray(minOf(maxBytes, 8 * 1024))
    val output = ByteArrayOutputStream(buffer.size)
    var remaining = maxBytes
    while (remaining > 0) {
        val count = read(buffer, 0, minOf(buffer.size, remaining))
        when {
            count < 0 -> break
            count == 0 -> {
                val next = read()
                if (next < 0) break
                output.write(next)
                remaining--
            }
            else -> {
                output.write(buffer, 0, count)
                remaining -= count
            }
        }
    }
    return output.toByteArray()
}
