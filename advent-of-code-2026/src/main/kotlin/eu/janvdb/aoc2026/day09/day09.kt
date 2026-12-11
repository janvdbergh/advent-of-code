package eu.janvdb.aoc2026.day09

import eu.janvdb.aoc2026.day09.Symbol.*
import eu.janvdb.aocutil.kotlin.CellIndex
import eu.janvdb.aocutil.kotlin.Matrix
import eu.janvdb.aocutil.kotlin.MutableMatrix
import eu.janvdb.aocutil.kotlin.point2d.Direction
import eu.janvdb.aocutil.kotlin.readLines

const val FILENAME = "input09-test.txt"
//const val FILENAME = "input09.txt"

fun main() {
    val map = Map.parse(readLines(2026, FILENAME))

    val completedMap = map.complete()
    println(completedMap)
    println(completedMap.getTotalCost())

    val fixedMap = completedMap.fix()
    println(fixedMap)
    println(fixedMap?.getTotalCost())
}

class NotCompletableException : RuntimeException()

enum class Symbol(
    val ch: Char,
    val goesUp: Boolean?,
    val goesRight: Boolean?,
    val goesDown: Boolean?,
    val goesLeft: Boolean?,
    val cost: Int
) {
    DAMAGED('.', null, null, null, null, 0),
    OBSTRUCTION('#', false, false, false, false, 0),
    VERTICAL('|', true, false, true, false, 2),
    HORIZONTAL('-', false, true, false, true, 3),
    DOWN_RIGHT('F', false, true, true, false, 5),
    DOWN_LEFT('7', false, false, true, true, 7),
    UP_RIGHT('L', true, true, false, false, 11),
    UP_LEFT('J', true, false, false, true, 13);

    override fun toString() = "$ch"

    companion object {
        fun parse(ch: Char): Symbol {
            return entries.first { ch == it.ch }
        }
    }
}

data class Map(val matrix: Matrix<Symbol>) {

    fun fix(): Map? {
        val newMatrix = matrix.buildLoop()
        return if (newMatrix != null) Map(newMatrix) else null
    }

    fun complete(): Map {
        return Map(matrix.complete())
    }

    fun getTotalCost(): Long {
        var cost = 0L
        for (row in 0..<matrix.height) {
            for (col in 0..<matrix.width) {
                cost += matrix[row, col].cost * (1 + row + col * 1000L)
            }
        }
        return cost
    }

    override fun toString(): String {
        val builder = StringBuilder()
        for (row in 0..<matrix.height) {
            for (col in 0..<matrix.width) {
                builder.append(matrix[row, col].ch)
            }
            builder.append('\n')
        }
        return builder.toString()
    }

    companion object {
        fun parse(lines: List<String>): Map {
            val symbols = lines.map { line -> line.map { ch -> Symbol.parse(ch) } }
            return Map(Matrix.of(symbols))
        }
    }
}

fun Matrix<Symbol>.deducePossibleValues(index: CellIndex): List<Symbol> {
    fun ok(needsX: Boolean?, goesX: Boolean?): Boolean {
        if (needsX == true) return goesX != false
        if (needsX == false) return goesX != true
        return true
    }

    val up = getOrDefault(index.row - 1, index.col, OBSTRUCTION)
    val right = getOrDefault(index.row, index.col + 1, OBSTRUCTION)
    val down = getOrDefault(index.row + 1, index.col, OBSTRUCTION)
    val left = getOrDefault(index.row, index.col - 1, OBSTRUCTION)

    val needsDown = down.goesUp
    val needsUp = up.goesDown
    val needsRight = right.goesLeft
    val needsLeft = left.goesRight

    val symbols = Symbol.entries
        .filter { it != OBSTRUCTION }
        .filter { it != DAMAGED }
        .filter { symbol ->
            ok(needsUp, symbol.goesUp)
                    && ok(needsRight, symbol.goesRight)
                    && ok(needsDown, symbol.goesDown)
                    && ok(needsLeft, symbol.goesLeft)
        }

    return symbols
}

fun Matrix<Symbol>.complete(): Matrix<Symbol> {
    fun updateMatrix(matrix: MutableMatrix<Symbol>): Boolean {
        var updated = false

        matrix.indices().forEach { cellIndex ->
            if (matrix[cellIndex] == DAMAGED) {
                val newSymbols = matrix.deducePossibleValues(cellIndex)
                if (newSymbols.isEmpty()) throw NotCompletableException()
                if (newSymbols.size == 1) {
                    matrix[cellIndex] = newSymbols[0]
                    updated = true
                }
            }
        }

        return updated
    }

    val newMatrix = updateWith {
        @Suppress("ControlFlowWithEmptyBody")
        while (updateMatrix(it)) {
        }
    }
    return newMatrix
}

val start = CellIndex(0, 0)

fun Matrix<Symbol>.buildLoop(
    current: CellIndex = start,
    direction: Direction = Direction.N,
    remaining: Int = indices().count { this[it] != OBSTRUCTION }
): Matrix<Symbol>? {
    val newRemaining = remaining - 1

    val nextDirection = when (this[current]) {
        DAMAGED -> null
        OBSTRUCTION -> null
        VERTICAL -> direction
        HORIZONTAL -> direction
        DOWN_RIGHT -> if (direction == Direction.N) Direction.E else Direction.S
        DOWN_LEFT -> if (direction == Direction.N) Direction.W else Direction.S
        UP_RIGHT -> if (direction == Direction.S) Direction.E else Direction.N
        UP_LEFT -> if (direction == Direction.S) Direction.W else Direction.N
    }
    if (nextDirection == null) return null

    val next = current.move(nextDirection)

    if (next == start) {
        if (newRemaining == 0) return this
        return null
    }

    if (this[next] != DAMAGED) {
        return buildLoop(next, nextDirection, newRemaining)
    }

    val possibleValues = this.deducePossibleValues(next)
    if (possibleValues.isEmpty()) return null
    return possibleValues.firstNotNullOfOrNull {
        val newMatrix = toMutableMatrix()
        newMatrix[next] = it
        try {
            newMatrix.complete().buildLoop(next, nextDirection, newRemaining)
        } catch (_: NotCompletableException) {
            null
        }
    }
}