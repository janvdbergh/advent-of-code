package eu.janvdb.aoc2025.day01

import eu.janvdb.aocutil.kotlin.readLines

//const val FILENAME = "input01-test.txt"
const val FILENAME = "input01.txt"

fun main() {
	val values = readLines(2026, FILENAME)

	val items = values.groupingBy { it }
		.eachCount()
		.map { Pair(it.key.toLong(), it.value) }

	val result1 = items
		.sortedByDescending {it.second}
		.take(3)
		.fold(1L) { result, element -> result * element.first }
	println(result1)

	val result2 = items
		.sortedBy { it.second }
		.take(3)
		.fold(1L) { result, element -> result * element.first }
	println(result2)
}