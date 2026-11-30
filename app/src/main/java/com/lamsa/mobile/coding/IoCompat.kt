package com.lamsa.mobile.coding

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Reads no more than [maxBytes] without relying on the API-33-only `InputStream.readNBytes`. */
internal fun InputStream.readUpTo(maxBytes: Int): ByteArray {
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

/** Drains the stream to EOF while retaining at most [maxBytes] and recording whether bytes were omitted. */
internal fun InputStream.drainCapped(maxBytes: Int): CappedRead {
    require(maxBytes >= 0) { "maxBytes must not be negative" }
    val output = ByteArrayOutputStream(minOf(maxBytes, 8 * 1024))
    val buffer = ByteArray(8 * 1024)
    var truncated = false
    while (true) {
        val count = read(buffer)
        if (count < 0) break
        if (count == 0) {
            val next = read()
            if (next < 0) break
            if (output.size() < maxBytes) output.write(next) else truncated = true
            continue
        }
        val remaining = maxBytes - output.size()
        val kept = minOf(count, remaining.coerceAtLeast(0))
        if (kept > 0) output.write(buffer, 0, kept)
        if (kept < count) truncated = true
    }
    return CappedRead(output.toByteArray(), truncated)
}

internal data class CappedRead(val bytes: ByteArray, val truncated: Boolean)
