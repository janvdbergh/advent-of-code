package eu.janvdb.aoc2026.day02

import eu.janvdb.aocutil.kotlin.readFile

val WAYPOINTS = listOf('r', 'o', 'y', 'g', 'b', 'v')
val WAYPOINT_MAP = WAYPOINTS.mapIndexed { index, ch -> Pair(ch, index) }.toMap()

//const val FILENAME = "input02-test.txt"
const val FILENAME = "input02.txt"

fun main() {
	val program = readFile(2026, FILENAME).toList()

	part1(program)
	part2(program)
}

fun part1(program: List<Char>) {
	val result = program.fold(0L, ::makeMove)
	println(result)
}

fun part2(program: List<Char>) {
	var current = 0L
	var remainingMoves = program.groupingBy { it }.eachCount()
	while (remainingMoves.isNotEmpty()) {
		val best = remainingMoves.keys
			.filter { remainingMoves[it]!! > 0 }
			.map { Pair(makeMove(current, it), removeMove(remainingMoves, it)) }
			.maxBy { it.first }
		current = best.first
		remainingMoves = best.second
	}

	println(current)
}

fun removeMove(remainingMoves: Map<Char, Int>, move: Char): Map<Char, Int> {
	return remainingMoves.plus(Pair(move, remainingMoves[move]!! - 1))
		.filter { it.value > 0 }
}

fun makeMove(current: Long, nextWayPoint: Char): Long {
	val waypointOffset = WAYPOINT_MAP[nextWayPoint]!!

	val currentOffset = current % WAYPOINTS.size
	val repeats = current / WAYPOINTS.size
	val result =
		if (currentOffset < waypointOffset) repeats * WAYPOINTS.size + waypointOffset else (repeats + 1) * WAYPOINTS.size + waypointOffset
	return result
}
