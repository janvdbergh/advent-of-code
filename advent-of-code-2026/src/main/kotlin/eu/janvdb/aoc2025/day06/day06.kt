package eu.janvdb.aoc2025.day06

import eu.janvdb.aocutil.kotlin.point2d.Point2D
import eu.janvdb.aocutil.kotlin.readLines

//const val FILENAME = "input06-test.txt"
const val FILENAME = "input06.txt"

fun main() {
	val pairs = readLines(2026, FILENAME)
		.map { it.split("-") }
		.associate { parts ->
			Pair(
				parts[0].toInt(),
				parts[1].split(",").map { it.toInt() }.toSet()
			)
		}

	val indices = pairs.keys + pairs.values.flatten()

	val pieces = indices.map { index ->
		Piece(
			index, pairs.getOrDefault(index, listOf())
				+ pairs.filter { pair -> pair.value.contains(index) }.map { pair -> pair.key })
	}.sortedBy { it.index }

	val map = Puzzle(pieces).map
	map.part1()
	map.part2()
}

data class Piece(val index: Int, val links: List<Int>)

data class Map(val pieces: List<List<Piece>>) {
	val width = pieces[0].size
	val height = pieces.size

	fun part1() {
		println(pieces[height / 2][width / 2].index)
	}

	fun part2() {
		println(indexOf(1))
		println(indexOf(2))
		println(indexOf(3))
		println(indexOf(7))
		println(indexOf(2026))
	}

	private fun indexOf(pieceIndex: Int): Point2D? {
		for (row in (0..<height)) {
			for (col in (0..<width)) {
				if (pieces[row][col].index == pieceIndex) return Point2D(row, col)
			}
		}

		return null
	}
}

data class Puzzle(val pieces: List<Piece>) {
	val cornerPieces = pieces.filter { it.links.size == 2 }
	val middlePieces = pieces.filter { it.links.size == 4 }
	val map = calculateMap()

	private fun calculateMap(): Map {
		val corner0 = cornerPieces.first()
		val border0 = completeBorder(corner0, get(corner0.links[0]))
		val corner1 = border0.last()
		val border1 = completeBorder(corner1, corner1.links.map(this::get).first { !border0.contains(it) })

		val result = mutableListOf(mutableListOf<Piece>())
		border1.forEach { result[0].add(it) }
		border0.reversed().drop(1).forEach { result.add(mutableListOf(it)) }

		val piecesRemaining = pieces.toMutableSet()
		piecesRemaining -= border0
		piecesRemaining -= border1
		for (row in (1..<border1.size)) {
			for (col in (1..<border0.size)) {
				val next =
					piecesRemaining.filter { it.links.contains(result[row - 1][col].index) && it.links.contains(result[row][col - 1].index) }
						.maxBy { it.links.size }
				result[row].add(next)
				piecesRemaining -= next
			}
		}

		return Map(result)
	}

	private fun get(index: Int): Piece = pieces.find { it.index == index }!!

	private fun completeBorder(start: Piece, next: Piece): List<Piece> {
		val result = mutableListOf(start, next)
		while (!cornerPieces.contains(result.last())) {
			val links = result.last().links.map(this::get)
			val link = links.first { !middlePieces.contains(it) && !result.contains(it) }
			result.add(link)
		}
		return result
	}
}