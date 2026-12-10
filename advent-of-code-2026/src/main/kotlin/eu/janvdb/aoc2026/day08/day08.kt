package eu.janvdb.aoc2026.day08

// Test
//const val SEED = "abcde"
//const val START = 60L - 1 + 100000000000000
//const val LENGTH = 8

// Real
const val SEED = "jshtfdmc"
const val START = 1345L - 1 + 100000000000000
const val LENGTH = 16

data class StringPart(val start: Long, val copyFromStart: Long, val length: Long)

fun main() {
    val parts = mutableListOf(StringPart(0, 0, SEED.length.toLong()))
    var totalLength = SEED.length.toLong()

    while (totalLength < START + LENGTH) {
        val startFrom = parts.size.toLong() - 1
        val length = parts.size.toLong()
        parts += StringPart(totalLength, startFrom, length)
        totalLength += length
    }

    fun getChar(index: Long): Char {
        val part = parts.findLast { it.start <= index }!!
        if (part.start == 0L) return SEED[index.toInt()]
        return getChar((part.length - index + part.start - 1) + part.copyFromStart)
    }

    val password = (START..<START + LENGTH).map { getChar(it) }.joinToString("")
    println(password)
}