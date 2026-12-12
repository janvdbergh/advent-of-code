package eu.janvdb.aocutil.kotlin

import java.util.*

private const val LARGE_VALUE = Long.MAX_VALUE / 2

fun <P, M> findShortestPath(
	start: P,
	endFunction: (P) -> Boolean,
	neighboursFunction: (P) -> Sequence<ShortestPathMove<P, M>>,
	expectedCostRemainingFunction: (P) -> Long,
	maxLength: Long = Long.MAX_VALUE
): ShortestPathState<P, M>? {
	val openList = PriorityQueue<ShortestPathState<P, M>>(compareBy { it.estimatedTotalCost })
	return findShortestPaths(
		start, endFunction, openList, neighboursFunction,
		expectedCostRemainingFunction, collectAllResults = false, maxLength = maxLength
	).firstOrNull()
}

fun <P, M> findShortestPath(
	start: P,
	end: P,
	neighboursFunction: (P) -> Sequence<ShortestPathMove<P, M>>,
	maxLength: Long = Long.MAX_VALUE
): ShortestPathState<P, M>? = findShortestPath(start, { it == end }, neighboursFunction, maxLength)

fun <P, M> findShortestPath(
	start: P,
	endFunction: (P) -> Boolean,
	neighboursFunction: (P) -> Sequence<ShortestPathMove<P, M>>,
	maxLength: Long = Long.MAX_VALUE
): ShortestPathState<P, M>? {
	val openList = ArrayDeque<ShortestPathState<P, M>>()
	return findShortestPaths(
		start, endFunction, openList, neighboursFunction,
		{ 0 }, collectAllResults = false, maxLength = maxLength
	).firstOrNull()
}

fun <P, M> findShortestPaths(
	start: P,
	endFunction: (P) -> Boolean,
	neighboursFunction: (P) -> Sequence<ShortestPathMove<P, M>>,
	maxLength: Long = Long.MAX_VALUE
): List<ShortestPathState<P, M>> {
	val openList = ArrayDeque<ShortestPathState<P, M>>()
	return findShortestPaths(
		start, endFunction, openList, neighboursFunction,
		{ 0 }, collectAllResults = true, maxLength = maxLength
	)
}

fun <P, M> findShortestPaths(
	start: P,
	end: P,
	neighboursFunction: (P) -> Sequence<ShortestPathMove<P, M>>,
	maxLength: Long = Long.MAX_VALUE
): List<ShortestPathState<P, M>> = findShortestPaths(start, { it == end }, neighboursFunction, maxLength)

private fun <P, M> findShortestPaths(
	start: P,
	endFunction: (P) -> Boolean,
	pointsToVisit: Queue<ShortestPathState<P, M>>,
	neighboursFunction: (P) -> Sequence<ShortestPathMove<P, M>>,
	heuristic: (P) -> Long,
	collectAllResults: Boolean,
	maxLength: Long
): List<ShortestPathState<P, M>> {
	val startH = heuristic(start)
	if (startH > maxLength) return emptyList()
	if (endFunction(start)) return listOf(ShortestPathState(null, null, start, 0, 0))

	val bestMap = HashMap<P, Long>()
	bestMap[start] = 0
	val result = mutableListOf<ShortestPathState<P, M>>()
	var currentResultCost = LARGE_VALUE

	pointsToVisit.add(ShortestPathState(null, null, start, 0, startH))

	while (pointsToVisit.isNotEmpty()) {
		val current = pointsToVisit.remove()
		(val state, val cost, val estimatedTotalCost) = current

		// Skip stale queue entries or paths that can no longer beat the best found goal
		if (cost > (bestMap[state] ?: LARGE_VALUE)) continue
		if (estimatedTotalCost > maxLength) continue
		if (if (collectAllResults) estimatedTotalCost > currentResultCost else estimatedTotalCost >= currentResultCost) continue

		// Goal check on POP guarantees optimality for Dijkstra / A* with admissible heuristics
		if (endFunction(state)) {
			if (cost < currentResultCost) {
				result.clear()
				currentResultCost = cost
			}
			result += current
			if (!collectAllResults) return result
			continue
		}

		for ((val nextState, val move, val nextCost = cost) in neighboursFunction(state)) {
			val newCost = cost + nextCost
			if (newCost > maxLength) continue

			val currentBest = bestMap[nextState] ?: LARGE_VALUE
			val isImprovement = newCost < currentBest || (collectAllResults && newCost == currentBest)
			if (!isImprovement) continue

			val h = heuristic(nextState)
			if (h >= LARGE_VALUE) continue // Dead-end pruning
			val newEstimatedTotal = newCost + h
			if (newEstimatedTotal > maxLength) continue
			if (if (collectAllResults) newEstimatedTotal > currentResultCost else newEstimatedTotal >= currentResultCost) continue

			bestMap[nextState] = newCost
			pointsToVisit.add(ShortestPathState(current, move, nextState, newCost, newEstimatedTotal))
		}
	}

	return result
}

data class ShortestPathMove<P, M>(val nextState: P, val move: M, val cost: Long)

data class ShortestPathState<P, M>(
	val previous: ShortestPathState<P, M>?,
	val move: M?,
	val state: P,
	val cost: Long,
	val estimatedTotalCost: Long = cost
) {
	fun getStates(): Sequence<P> {
		return getStatesWithCost().map { it.first }
	}

	fun getMoves(): Sequence<M> {
		return sequence {
			var current: ShortestPathState<P, M>? = this@ShortestPathState
			while (current != null) {
				val move = current.move
				if (move != null) yield(move)
				current = current.previous
			}
		}
	}

	fun getStatesWithCost(): Sequence<Pair<P, Long>> {
		return sequence {
			var current: ShortestPathState<P, M>? = this@ShortestPathState
			while(current != null) {
				yield(Pair(current.state, current.cost))
				current = current.previous
			}
		}
	}

	override fun toString(): String {
		val str = "$state ($cost)"
		if (previous == null) return str
		return "$previous -> $str"
	}
}