package eu.janvdb.aocutil.kotlin

import kotlin.math.max
import kotlin.math.min

data class SimpleRange(val start: Long, val endInclusive: Long) : Comparable<SimpleRange> {
	fun length() = if (isEmpty()) 0 else endInclusive - start + 1
	fun includes(value: Long) = value in start..endInclusive

	fun overlapsWith(other: SimpleRange): Boolean {
		if (endInclusive < other.start) return false
		if (other.endInclusive < start) return false
		return true
	}

	fun canJoin(other: SimpleRange): Boolean {
		if (endInclusive < other.start - 1) return false
		if (other.endInclusive < start - 1) return false
		return true
	}

	fun intersectWith(other: SimpleRange): SimpleRange {
		return SimpleRange(max(this.start, other.start), min(this.endInclusive, other.endInclusive))
	}

	fun join(other: SimpleRange): SimpleRange {
		assert(canJoin(other))
		return SimpleRange(min(start, other.start), max(endInclusive, other.endInclusive))
	}

	fun subtract(other: SimpleRange): CombinedRange {
		if (overlapsWith(other)) {
			return CombinedRange(
				sequenceOf(SimpleRange(start, other.start - 1), SimpleRange(other.endInclusive + 1, endInclusive))
					.filter { !it.isEmpty() }
					.toSortedSet()
			)
		}
		return CombinedRange(sortedSetOf(this))
	}

	fun move(steps: Long): SimpleRange {
		return SimpleRange(start + steps, endInclusive + steps)
	}

	fun apply(operation: (Long) -> Long): SimpleRange {
		val newStart = operation(start)
		val newEndInclusive = operation(endInclusive)
		if (newStart < newEndInclusive)
			return SimpleRange(newStart, newEndInclusive)
		else
			return SimpleRange(newEndInclusive, newStart)
	}

	fun isEmpty(): Boolean {
		return endInclusive < start
	}

	fun isNotEmpty(): Boolean {
		return start <= endInclusive
	}

	override fun toString() = "$start..$endInclusive"

	override fun compareTo(other: SimpleRange): Int {
		if (start < other.start) return -1
		if (start > other.start) return 1
		if (endInclusive < other.endInclusive) return -1
		if (endInclusive > other.endInclusive) return 1
		return 0
	}
}

fun Iterable<SimpleRange>.combine(): List<SimpleRange> {
	val ranges = this.sorted()
	if (ranges.isEmpty()) return listOf()

	val result = mutableListOf<SimpleRange>()
	var current = ranges.first()
	for(i in 1..ranges.lastIndex) {
		val next = ranges[i]
		if (current.canJoin(next)) {
			current = current.join(next)
		} else {
			result.add(current)
			current = next
		}
	}
	result.add(current)

	return result
}