package eu.janvdb.aoc2026.day09

import eu.janvdb.aocutil.kotlin.Color
import eu.janvdb.aocutil.kotlin.printColor
import eu.janvdb.aocutil.kotlin.readLines
import java.util.*

//const val FILENAME = "input09-test.txt"
//const val FILENAME = "input09.txt"
const val FILENAME = "input09-completed2.txt"

data class RowCol(val row: Int, val col: Int) {
	fun up() = RowCol(row - 1, col)
	fun down() = RowCol(row + 1, col)
	fun left() = RowCol(row, col - 1)
	fun right() = RowCol(row, col + 1)
	fun neighbours() = sequenceOf(up(), right(), down(), left())
}

enum class Symbol(
	val score: Int,
	val inputSymbol: Char,
	val printSymbol: Char,
	val hasUp: Boolean = false,
	val hasRight: Boolean = false,
	val hasDown: Boolean = false,
	val hasLeft: Boolean = false
) {
	OBSTRUCTION(0, '#', 'X'),
	VERTICAL(2, '|', '│', hasUp = true, hasDown = true),
	HORIZONTAL(3, '-', '─', hasRight = true, hasLeft = true),
	DOWN_RIGHT(5, 'F', '┌', hasRight = true, hasDown = true),
	DOWN_LEFT(7, '7', '┐', hasDown = true, hasLeft = true),
	UP_RIGHT(11, 'L', '└', hasUp = true, hasRight = true),
	UP_LEFT(13, 'J', '┘', hasUp = true, hasLeft = true);

	companion object {
		fun of(ch: Char) = Symbol.entries.find { it.inputSymbol == ch || it.printSymbol == ch }
	}
}

data class Wire(val points: Set<RowCol>)

class SymbolMatrix(val width: Int, val height: Int, val symbols: Array<Symbol?>) {
	fun print() {
		val wires = findWires()
		val colors = wires.asSequence()
			.flatMapIndexed { index, wire ->
				wire.points.asSequence().map { Pair(it, Color.entries[1 + index.mod(Color.entries.size - 1)]) }
			}
			.toMap()

		for (row in 0..<height) {
			for (col in 0..<width) {
				val color = colors[RowCol(row, col)] ?: Color.BLACK
				printColor(color, get(row, col)?.printSymbol ?: '⋅')
			}
			println()
		}
		println("${wires.size} wires")
		println("${indices().count { get(it) == null }} damaged cells")
	}

	fun complete(pointsToCheck: List<RowCol> = indices().toList()) {
		val toDo = LinkedList(pointsToCheck)

		while (toDo.isNotEmpty()) {
			val rowCol = toDo.removeFirst()
			if (get(rowCol) == null) {
				val possibleSymbols = getPossibleSymbols(rowCol)
				if (possibleSymbols.size == 1) {
					set(rowCol, possibleSymbols.first())
					toDo += rowCol.neighbours()
				}
			}
		}
	}

	fun score(): Long {
		return (0..<height).asSequence().flatMap { row ->
			(0..<width).asSequence().map { col ->
				val score = get(row, col)?.score ?: 0
				(1L + col * 1000 + row) * score
			}
		}.sum()
	}

	private fun getPossibleSymbols(rowCol: RowCol): List<Symbol> {
		val current = get(rowCol)
		if (current != null) return listOf(current)

		val goesUp = get(rowCol.row - 1, rowCol.col)?.hasDown
		val goesRight = get(rowCol.row, rowCol.col + 1)?.hasLeft
		val goesDown = get(rowCol.row + 1, rowCol.col)?.hasUp
		val goesLeft = get(rowCol.row, rowCol.col - 1)?.hasRight

		return Symbol.entries.asSequence()
			.filter { it != Symbol.OBSTRUCTION }
			.filter {
				fun matches(goesX: Boolean?, hasX: Boolean) =
					(goesX == true && hasX) || (goesX == false && !hasX) || (goesX == null)

				matches(goesUp, it.hasUp) && matches(goesRight, it.hasRight)
						&& matches(goesDown, it.hasDown) && matches(goesLeft, it.hasLeft)
			}
			.toList()
	}

	private fun findWires(): List<Wire> {
		val remainingPoints = indices().filter {
			val symbol = get(it)
			symbol != null && symbol != Symbol.OBSTRUCTION
		}.toMutableSet()

		fun followWire(p1: RowCol, p2: RowCol): Sequence<RowCol> {
			return sequence {
				var previous = p1
				var current = p2
				while (get(current) != null) {
					if (!remainingPoints.contains(current)) {
						println("Closed loop detected")
						break
					}

					remainingPoints.remove(current)
					val next = nextPoints(current)!!.first { it != previous }
					yield(next)
					previous = current
					current = next
				}

				remainingPoints.remove(current)
			}
		}

		val wires = mutableListOf<Wire>()
		while (remainingPoints.isNotEmpty()) {
			val current = remainingPoints.first()
			remainingPoints.remove(current)

			if (get(current) != null) {
				val nextPoints = nextPoints(current)!!.toList()
				val startPoints = followWire(current, nextPoints[0])
				val endPoints = followWire(current, nextPoints[1])

				wires.add(Wire((startPoints + endPoints + nextPoints + current).toSet()))
			}
		}
		return wires
	}

	private fun nextPoints(current: RowCol): Sequence<RowCol>? {
		val symbol = get(current) ?: return null
		[val row, val col] = current
		return sequence {
			if (symbol.hasUp) yield(RowCol(row - 1, col))
			if (symbol.hasRight) yield(RowCol(row, col + 1))
			if (symbol.hasDown) yield(RowCol(row + 1, col))
			if (symbol.hasLeft) yield(RowCol(row, col - 1))
		}
	}

	fun indices() = (0..<height).asSequence()
		.flatMap { row -> (0..<width).asSequence().map { col -> RowCol(row, col) } }

	private fun get(row: Int, col: Int) =
		if (row in 0..<height && col in 0..<width) symbols[row * width + col] else Symbol.OBSTRUCTION

	fun get(rowCol: RowCol) = get(rowCol.row, rowCol.col)

	private fun set(rowCol: RowCol, value: Symbol) {
		symbols[rowCol.row * width + rowCol.col] = value
	}

	companion object {
		fun parse(lines: List<String>): SymbolMatrix {
			val width = lines[0].length
			val height = lines.size
			val symbols = Array(width * height) { Symbol.of(lines[it / width][it.mod(width)]) }
			return SymbolMatrix(width, height, symbols)
		}
	}
}

fun main() {
	val puzzle = SymbolMatrix.parse(readLines(2026, FILENAME))
	puzzle.complete()
	puzzle.print()
	println(puzzle.score())
}

