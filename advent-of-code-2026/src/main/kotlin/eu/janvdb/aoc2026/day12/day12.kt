package eu.janvdb.aoc2026.day12

import eu.janvdb.aocutil.kotlin.Matrix
import eu.janvdb.aocutil.kotlin.ShortestPathMove
import eu.janvdb.aocutil.kotlin.findShortestPath
import eu.janvdb.aocutil.kotlin.point2d.Point2D
import eu.janvdb.aocutil.kotlin.readGroupedLines

//const val FILENAME = "input12-test.txt"
const val FILENAME = "input12.txt"

const val ROOM_TO_SOLVE = 'T'
const val LEVELS = 9

fun main() {
	val roomDefinitions = readGroupedLines(2026, FILENAME)
		.chunked(3)
		.map(Room::parse)

	val puzzle = Puzzle(roomDefinitions)
	println(puzzle.solve())
}

data class Room(val name: Char, val mundaneMatrix: Matrix<Boolean>, val recursiveMatrix: Matrix<Char>) {
	companion object {
		fun parse(lines: List<List<String>>): Room {
			val name = lines[0][0][6]
			val recursive = Matrix.of(lines[1].map { it.toList() })
			val mundane = Matrix.of(lines[2].map { it.map { ch -> ch == '.' } })
			return Room(name, mundane, recursive)
		}
	}
}

data class CacheKey(val roomKey: Char, val from: Point2D, val to: Point2D)

class Puzzle(roomDefinitions: List<Room>) {
	val rooms = roomDefinitions.associateBy { it.name }
	val blockSize = roomDefinitions[0].mundaneMatrix.width
	val fullEnd = blockSize * blockSize - 1
	val fullMiddle = blockSize * blockSize / 2

	val leftMid = Point2D(0, blockSize / 2)
	val rightMid = Point2D(blockSize - 1, blockSize / 2)
	val topMid = Point2D(blockSize / 2, 0)
	val bottomMid = Point2D(blockSize / 2, blockSize - 1)
	val midPoints = listOf(leftMid, rightMid, topMid, bottomMid)

	val shortestPaths = calculateShortestPaths()

	fun solve(): Long? {
		return shortestPaths[CacheKey(ROOM_TO_SOLVE, leftMid, rightMid)]
	}

	private fun calculateShortestPaths(): Map<CacheKey, Long> {
		var shortestPaths = mapOf<CacheKey, Long>()
		for (level in 0..LEVELS) {
			val next = rooms.values.flatMap { room ->
				midPoints.flatMap { from ->
					midPoints.filter { it != from }.mapNotNull { to ->
						val cost = if (level == 0) calculateMundaneShortestPath(room, from, to)
						else calculateRecursiveShortestPath(shortestPaths, room, from, to)
						if (cost == null) null else Pair(CacheKey(room.name, from, to), cost)
					}
				}
			}.toMap()
			shortestPaths = next
		}

		return shortestPaths
	}

	private fun calculateMundaneShortestPath(room: Room, from: Point2D, to: Point2D): Long? {
		fun neighbors(point: Point2D): Sequence<ShortestPathMove<Point2D, Nothing?>> {
			return point.horizontalAndVerticalNeighbors()
				.filter { room.mundaneMatrix.getOrDefault(it.y, it.x, false) }
				.map { ShortestPathMove(it, null, 1) }
		}

		val shortestPath = findShortestPath(from, to, ::neighbors)
		return shortestPath?.cost
	}

	private fun calculateRecursiveShortestPath(
		previous: Map<CacheKey, Long>,
		room: Room,
		from: Point2D,
		to: Point2D
	): Long? {
		fun entryToFullCoordinates(p: Point2D): Point2D {
			return when (p) {
				leftMid -> Point2D(0, fullMiddle)
				rightMid -> Point2D(fullEnd, fullMiddle)
				topMid -> Point2D(fullMiddle, 0)
				bottomMid -> Point2D(fullMiddle, fullEnd)
				else -> throw IllegalStateException()
			}
		}

		fun neighbourPoints(point: Point2D): Sequence<Point2D> {
			val filter =
				{ p: Point2D -> p.x >= 0 && p.y >= 0 && p.x < blockSize * blockSize && p.y < blockSize * blockSize }

			val localX = point.x.mod(blockSize)
			val localY = point.y.mod(blockSize)

			if (localX == 0) {
				// left side
				return sequenceOf(
					point.left(),
					point.right(blockSize - 1),
					point.right(blockSize / 2).up(blockSize / 2),
					point.right(blockSize / 2).down(blockSize / 2),
				).filter(filter)
			}

			if (localX == blockSize - 1) {
				// right side
				return sequenceOf(
					point.right(1),
					point.left(blockSize - 1),
					point.left(blockSize / 2).up(blockSize / 2),
					point.left(blockSize / 2).down(blockSize / 2),
				).filter(filter)
			}

			if (localY == 0) {
				// top side
				return sequenceOf(
					point.up(1),
					point.down(blockSize - 1),
					point.down(blockSize / 2).left(blockSize / 2),
					point.down(blockSize / 2).right(blockSize / 2),
				).filter(filter)
			}

			if (localY == blockSize - 1) {
				// down side
				return sequenceOf(
					point.down(1),
					point.up(blockSize - 1),
					point.up(blockSize / 2).left(blockSize / 2),
					point.up(blockSize / 2).right(blockSize / 2),
				).filter(filter)
			}

			throw IllegalStateException()
		}

		fun addCost(from: Point2D, to: Point2D): ShortestPathMove<Point2D, Nothing?>? {
			if (from.manhattanDistanceTo(to) == 1) return ShortestPathMove(to, null, 1)

			val roomKey = room.recursiveMatrix[from.y / blockSize, from.x / blockSize]
			val cacheKey = CacheKey(
				roomKey,
				Point2D(from.x.mod(blockSize), from.y.mod(blockSize)),
				Point2D(to.x.mod(blockSize), to.y.mod(blockSize))
			)
			val cost = previous[cacheKey]
			return if (cost == null) null else ShortestPathMove(to, null, cost)
		}

		fun neighbors(point: Point2D): Sequence<ShortestPathMove<Point2D, Nothing?>> {
			return neighbourPoints(point).mapNotNull { addCost(point, it) }
		}

		val shortestPath = findShortestPath(entryToFullCoordinates(from), entryToFullCoordinates(to), ::neighbors)

		return shortestPath?.cost
	}
}