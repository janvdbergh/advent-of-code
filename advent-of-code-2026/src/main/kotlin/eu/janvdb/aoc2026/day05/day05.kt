package eu.janvdb.aoc2026.day05

import java.util.*

// Test
//val BUTTONS: List<Button> = listOf(
//	Button("[9]") { it * 10 + 9 },
//	Button("[*9]") { it * 9 },
//	Button("[/2]") { it / 2 },
//	Button("[1->9]") { replace(it, 1, 9) },
//	Button("[oct]") { toOct(it) },
//	Button("[bksp]", { it / 10 }),
//)

// Real
val BUTTONS: List<Button> = listOf(
	Button("[1->9]") { replace(it, 1, 9) },
	Button("[0->7]") { replace(it, 0, 7) },
	Button("[bksp]", { it / 10 }),
	Button("[*6]") { it * 6 },
	Button("[*9]") { it * 9 },
	Button("[9]") { it * 10 + 9 },
	Button("[2]") { it * 10 + 2 },
	Button("[oct]") { toOct(it) },
	Button("[/3]") { it / 3 },
)

fun main() {
	// Part 1
	val result = (1..3)
		.fold(setOf(0)) { acc, _ -> pressButtons(acc) }
	println(result.sum())

	// Part 2
	val toDo = LinkedList<Int>()
	toDo += 0
	val reachedNumbers = mutableSetOf<Int>()
	while (!toDo.isEmpty()) {
		val value = toDo.remove()

		if (reachedNumbers.contains(value)) continue
		reachedNumbers += value

		val step = pressButtons(value)
		toDo += step
	}

	println(reachedNumbers.sum())
}

fun pressButtons(values: Set<Int>): Set<Int> {
	return values.asSequence().flatMap { pressButtons(it) }.toSet()
}

fun pressButtons(value: Int): Set<Int> {
	return BUTTONS
		.map { it.function(value) }
		.filter { it < 10000 }
		.toSet() + value
}

data class Button(val name: String, val function: (Int) -> Int)

fun replace(value: Int, from: Int, to: Int): Int {
	if (value < 10) {
		return if (value == from) to else value
	}

	val digit = value % 10
	return (if (digit == from) to else digit) + 10 * replace(value / 10, from, to)
}

fun toOct(value: Int): Int {
	var result = 0
	var current = value
	var factor = 1
	while (current > 0) {
		val digit = current % 8
		result += digit * factor
		current /= 8
		factor *= 10
	}
	return result
}