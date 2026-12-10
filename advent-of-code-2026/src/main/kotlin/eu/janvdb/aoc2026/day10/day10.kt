package eu.janvdb.aoc2026.day10

import eu.janvdb.aocutil.kotlin.CellIndex
import eu.janvdb.aocutil.kotlin.Matrix
import eu.janvdb.aocutil.kotlin.MutableMatrix
import eu.janvdb.aocutil.kotlin.ShortestPathMove
import eu.janvdb.aocutil.kotlin.findShortestPath
import eu.janvdb.aocutil.kotlin.point2d.Direction
import eu.janvdb.aocutil.kotlin.readGroupedLines

//const val FILENAME = "input10-test.txt"
const val FILENAME = "input10.txt"

fun main() {
    val puzzles = readGroupedLines(2026, FILENAME).map(Puzzle::parse)

    val part1Costs = puzzles.map { it.solve1() }.toList()
    val part1 = part1Costs.fold(1L) { a, b -> a * b }
    println(part1)

    val part2Costs = puzzles.map { it.solve2() }
    val part2 = part2Costs.fold(1L) { a, b -> a * b }
    println(part2)
}

data class Puzzle(val matrix: Matrix<Boolean>, val robots: List<CellIndex>, val shelters: Set<CellIndex>) {
    fun solve1(): Int {
        fun nextStates(state: CellIndex): Sequence<ShortestPathMove<CellIndex, Any?>> {
            return Direction.entries.asSequence()
                .map { state.move(it) }
                .filter { matrix.getOrDefault(it, false) }
                .map { ShortestPathMove(it, null, 1) }
        }

        fun isEndState(state: CellIndex) = shelters.contains(state)

        fun solveOneRobot(start: CellIndex): Int {
            return findShortestPath(start, ::isEndState, ::nextStates)!!.cost
        }

        return robots.sumOf { solveOneRobot(it) }
    }

    fun solve2(): Int {
        // 1. Precompute exact distance from every reachable cell to the nearest shelter (multi-source BFS)
        fun calculateDistancesToNearestShelter(): MutableMatrix<Int> {
            val distToShelter = MutableMatrix.of(matrix.width, matrix.height, Int.MAX_VALUE / 2)
            val queue = ArrayDeque<CellIndex>()
            for (shelter in shelters) {
                distToShelter[shelter] = 0
                queue.add(shelter)
            }
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                val nextDist = distToShelter[current] + 1
                for (dir in Direction.entries) {
                    val next = current.move(dir)
                    if (matrix.getOrDefault(next, false) && nextDist < distToShelter[next]) {
                        distToShelter[next] = nextDist
                        queue.add(next)
                    }
                }
            }
            return distToShelter
        }

        val distancesToShelter = calculateDistancesToNearestShelter()

        fun moveRobot(robot: CellIndex, direction: Direction): CellIndex {
            val result = robot.move(direction)
            return if (matrix.getOrDefault(result, false)) result else robot
        }

        fun nextStates(state: List<CellIndex>): Sequence<ShortestPathMove<List<CellIndex>, Any?>> {
            return Direction.entries.asSequence()
                .map { direction -> state.map { moveRobot(it, direction) } }
                .filter { it != state }
                .map { ShortestPathMove(it, null, 1) }
        }

        fun isEndState(state: List<CellIndex>) = state.all { shelters.contains(it) }

        fun heuristic(state: List<CellIndex>): Int = state.maxOf { distancesToShelter[it] }

        val result = findShortestPath(
            start = robots,
            endFunction = ::isEndState,
            neighboursFunction = ::nextStates,
            expectedCostRemainingFunction = ::heuristic
        )!!

        return result.cost
    }

    companion object {
        fun parse(lines: List<String>): Puzzle {
            val matrixText = Matrix.of(lines.map { line -> line.toList() })
            return Puzzle(
                matrixText.map { it != '#' },
                matrixText.cells().filter { it.second == '@' }.map { it.first }.toList(),
                matrixText.cells().filter { it.second == 'S' }.map { it.first }.toSet()
            )
        }
    }
}