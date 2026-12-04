package eu.janvdb.aoc2025.day04

import eu.janvdb.aocutil.kotlin.readLines

//const val FILENAME = "input04-test.txt"
const val FILENAME = "input04.txt"

fun main() {
	val lines = readLines(2026, FILENAME)

	val result = lines.sumOf(::calculateCost)
	println(result)

	val combined = lines.joinToString("")
	println(calculateCost(combined))
}

fun calculateCost(line: String): Int {
	var length = 1
	while (length <= line.length) {
		if (hasSolution(line, length)) return length
		length++
	}

	throw IllegalArgumentException("Can't calculate $line")
}

fun hasSolution(line: String, length: Int): Boolean {
	val solution = MutableList(length) { ' ' }

	for (it in line.indices) {
		if (line[it] == '?') continue
		if (solution[it % length] == ' ') solution[it % length] = line[it]
		if (line[it] != solution[it % length]) return false
	}

	return true
}
