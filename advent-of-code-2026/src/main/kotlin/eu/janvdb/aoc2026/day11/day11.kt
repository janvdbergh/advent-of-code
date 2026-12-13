package eu.janvdb.aoc2026.day11

import eu.janvdb.aocutil.kotlin.SimpleRange
import eu.janvdb.aocutil.kotlin.combine
import eu.janvdb.aocutil.kotlin.readLines
import kotlin.reflect.KFunction1

//const val FILENAME = "input11-test.txt"
const val FILENAME = "input11.txt"

fun main() {
	val program = Program.parse(readLines(2026, FILENAME))

	println(program.run(2026L))

	val reversed = program.runReverse(2026L)
	println(reversed)
	println(reversed.sumOf { it.length() })
}

data class Program(val instructions: List<Instruction>) {

	fun run(value: Long) = instructions.fold(value) { acc, instruction ->
		println(acc)
		println("  | $instruction")
		instruction.apply(acc)
	}

	fun runReverse(value: Long): List<SimpleRange> {
		val initialRange = SimpleRange(value, value)
		return instructions.reversed()
			.fold(listOf(initialRange)) { ranges, instruction ->
				println("$ranges")
				println("  | $instruction")
				ranges.flatMap { instruction.applyInverse(it) }.toList().combine()
			}
	}

	companion object {
		fun parse(lines: List<String>): Program {
			val instructions = lines.map(Instruction::parse)
			return Program(instructions)
		}
	}
}

interface Instruction {
	fun apply(acc: Long): Long
	fun applyInverse(range: SimpleRange): Sequence<SimpleRange>

	companion object {
		val createFunctions: List<KFunction1<String, Instruction?>> = listOf(
			AddInstruction::parse,
			SubInstruction::parse,
			IfLtSubInstruction::parse,
			IfLtAddInstruction::parse,
			IfGtSubInstruction::parse,
			IfGtAddInstruction::parse,
		)

		fun parse(line: String) = createFunctions.firstNotNullOf { it(line) }
	}
}

data class AddInstruction(val value: Long) : Instruction {
	override fun apply(acc: Long) = value + acc
	override fun applyInverse(range: SimpleRange) =
		sequenceOf(SimpleRange(range.start - value, range.endInclusive - value))

	override fun toString() = "acc = acc + $value"

	companion object {
		private val REGEX = Regex("acc = acc \\+ (-?\\d+)")

		fun parse(line: String): AddInstruction? {
			val match = REGEX.matchEntire(line) ?: return null
			return AddInstruction(match.groupValues[1].toLong())
		}
	}
}

data class SubInstruction(val value: Long) : Instruction {
	override fun apply(acc: Long) = value - acc
	override fun applyInverse(range: SimpleRange) =
		sequenceOf(SimpleRange(value - range.endInclusive, value - range.start))

	override fun toString() = "acc = $value - acc"

	companion object {
		private val REGEX = Regex("acc = (-?\\d+) - acc")

		fun parse(line: String): SubInstruction? {
			val match = REGEX.matchEntire(line) ?: return null
			return SubInstruction(match.groupValues[1].toLong())
		}
	}
}

data class IfLtSubInstruction(val value: Long, val cond: Long) : Instruction {
	override fun apply(acc: Long) = if (acc < cond) value - acc else acc

	override fun applyInverse(range: SimpleRange): Sequence<SimpleRange> {
		// In the normal flow all values >= value pass through.
		// In the inverse flow they do the same
		val range1 = SimpleRange(cond, Long.MAX_VALUE)
			.intersectWith(range)

		// In the normal flow all values < value are moved.
		// In the inverse flow they do the inverse
		val range2 = SimpleRange(Long.MIN_VALUE, cond - 1)
			.intersectWith(SimpleRange(value - range.endInclusive, value - range.start))

		return sequenceOf(range1, range2).filter { it.isNotEmpty() }
	}

	override fun toString() = "acc = $value - acc if acc < $cond"

	companion object {
		private val REGEX = Regex("acc = (-?\\d+) - acc if acc < (-?\\d+)")

		fun parse(line: String): IfLtSubInstruction? {
			val match = REGEX.matchEntire(line) ?: return null
			return IfLtSubInstruction(match.groupValues[1].toLong(), match.groupValues[2].toLong())
		}
	}
}

data class IfLtAddInstruction(val value: Long, val cond: Long) : Instruction {
	override fun apply(acc: Long) = if (acc < cond) value + acc else acc

	override fun applyInverse(range: SimpleRange): Sequence<SimpleRange> {
		// In the normal flow all values >= value pass through.
		// In the inverse flow they do the same
		val range1 = SimpleRange(cond, Long.MAX_VALUE)
			.intersectWith(range)

		// In the normal flow all values < value are moved.
		// In the inverse flow they do the inverse
		val range2 = SimpleRange(Long.MIN_VALUE, cond - 1)
			.intersectWith(SimpleRange(range.start - value, range.endInclusive - value))

		return sequenceOf(range1, range2).filter { it.isNotEmpty() }
	}

	override fun toString() = "acc = acc + $value if acc < $cond"

	companion object {
		private val REGEX = Regex("acc = acc \\+ (-?\\d+) if acc < (-?\\d+)")

		fun parse(line: String): IfLtAddInstruction? {
			val match = REGEX.matchEntire(line) ?: return null
			return IfLtAddInstruction(match.groupValues[1].toLong(), match.groupValues[2].toLong())
		}
	}
}

data class IfGtSubInstruction(val value: Long, val cond: Long) : Instruction {
	override fun apply(acc: Long) = if (acc > cond) value - acc else acc

	override fun applyInverse(range: SimpleRange): Sequence<SimpleRange> {
		// In the normal flow all values <= value pass through.
		// In the inverse flow they do the same
		val range1 = SimpleRange(Long.MIN_VALUE, cond)
			.intersectWith(range)

		// In the normal flow all values > value are moved.
		// In the inverse flow they do the inverse
		val range2 = SimpleRange(cond + 1, Long.MAX_VALUE)
			.intersectWith(SimpleRange(value - range.endInclusive, value - range.start))

		return sequenceOf(range1, range2).filter { it.isNotEmpty() }
	}

	override fun toString() = "acc = $value - acc if acc > $cond"

	companion object {
		private val REGEX = Regex("acc = (-?\\d+) - acc if acc > (-?\\d+)")

		fun parse(line: String): IfGtSubInstruction? {
			val match = REGEX.matchEntire(line) ?: return null
			return IfGtSubInstruction(match.groupValues[1].toLong(), match.groupValues[2].toLong())
		}
	}
}

data class IfGtAddInstruction(val value: Long, val cond: Long) : Instruction {
	override fun apply(acc: Long) = if (acc > cond) value + acc else acc

	override fun applyInverse(range: SimpleRange): Sequence<SimpleRange> {
		// In the normal flow all values <= value pass through.
		// In the inverse flow they do the same
		val range1 = SimpleRange(Long.MIN_VALUE, cond)
			.intersectWith(range)

		// In the normal flow all values > value are moved.
		// In the inverse flow they do the inverse
		val range2 = SimpleRange(cond + 1, Long.MAX_VALUE)
			.intersectWith(SimpleRange(range.start - value, range.endInclusive - value))

		return sequenceOf(range1, range2).filter { it.isNotEmpty() }
	}

	override fun toString() = "acc = acc + $value if acc > $cond"

	companion object {
		private val REGEX = Regex("acc = acc \\+ (-?\\d+) if acc > (-?\\d+)")

		fun parse(line: String): IfGtAddInstruction? {
			val match = REGEX.matchEntire(line) ?: return null
			return IfGtAddInstruction(match.groupValues[1].toLong(), match.groupValues[2].toLong())
		}
	}
}