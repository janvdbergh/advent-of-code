package eu.janvdb.aoc2026.day03

import eu.janvdb.aocutil.kotlin.point2d.Point2D
import eu.janvdb.aocutil.kotlin.readLines
import kotlin.math.min

//const val FILENAME = "input03-test.txt"
const val FILENAME = "input03.txt"

fun main() {
	val map = Map.parse(readLines(2026, FILENAME))

	println(map.countSquares())
}

data class Square(val points: Set<Point2D>) {
	companion object {
		fun create(x: Int, y: Int, size: Int, rotation: Int): Square {
			return Square(
				setOf(
					Point2D(x + rotation, y),
					Point2D(x + size, y + rotation),
					Point2D(x, y + size - rotation),
					Point2D(x + size - rotation, y + size)
				)
			)
		}
	}
}

data class Map(val points: List<List<Boolean>>) {
	val height = points.size
	val width = points[0].size

	fun countSquares(): Int {
		return getSquares().count()
	}

	fun getSquares(): Sequence<Square> {
		return (0..width).asSequence()
			.flatMap { x ->
				(0..height).asSequence()
					.flatMap { y ->
						(1..min(width - x - 1, height - y - 1)).asSequence()
							.flatMap { size ->
								(0..size - 1).asSequence()
									.map { rotation -> Square.create(x, y, size, rotation) }
							}
					}
			}
			.filter { this.contains(it) }
			.distinct()
	}

	fun contains(square: Square): Boolean {
		return square.points.all { this.contains(it) }
	}

	fun contains(p: Point2D): Boolean {
		(val x, val y) = p
		if (x < 0 || y < 0 || x >= width || y >= height) return false
		return points[y][x]
	}

	companion object {
		fun parse(input: List<String>): Map {
			val points = input.map { line -> line.toCharArray().map { ch -> ch == '#' } }
			return Map(points)
		}
	}
}