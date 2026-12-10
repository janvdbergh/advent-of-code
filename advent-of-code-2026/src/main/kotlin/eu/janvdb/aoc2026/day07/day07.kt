package eu.janvdb.aoc2026.day07

import eu.janvdb.aocutil.kotlin.Equation
import eu.janvdb.aocutil.kotlin.FractionalNumber
import eu.janvdb.aocutil.kotlin.GaussJordanSolver
import eu.janvdb.aocutil.kotlin.readLines

//const val FILENAME = "input07-test.txt"
const val FILENAME = "input07.txt"

val BETWEEN = Regex("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)")
val IS_FROM = Regex("([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)")
val IS_AT = Regex("([A-Z]+) is at (\\d+),(\\d+)")

fun main() {
    val puzzle = parse(readLines(2026, FILENAME))
    val values = puzzle.solve()

    println("Shovel: ${values["SHOVEL_x"]},${values["SHOVEL_y"]}")
    println("X: ${values["X_x"]},${values["X_y"]}")
}

fun parse(lines: List<String>): GaussJordanSolver {
    val equations = lines.flatMap(::parse)
    return GaussJordanSolver(equations)
}

fun parse(line: String): Sequence<Equation> {
    val betweenMatch = BETWEEN.find(line)
    if (betweenMatch != null) {
        val name1 = betweenMatch.groupValues[1]
        val name2 = betweenMatch.groupValues[2]
        val name3 = betweenMatch.groupValues[3]
        return sequenceOf(
            Equation(
                mapOf(
                    Pair("${name1}_x", FractionalNumber.of(2)),
                    Pair("${name2}_x", FractionalNumber.of(-1)),
                    Pair("${name3}_x", FractionalNumber.of(-1))
                ),
                FractionalNumber.of(0)
            ),
            Equation(
                mapOf(
                    Pair("${name1}_y", FractionalNumber.of(2)),
                    Pair("${name2}_y", FractionalNumber.of(-1)),
                    Pair("${name3}_y", FractionalNumber.of(-1))
                ),
                FractionalNumber.of(0)
            ),
        )
    }

    val isFromMatch = IS_FROM.find(line)
    if (isFromMatch != null) {
        val name1 = isFromMatch.groupValues[1]
        val name2 = isFromMatch.groupValues[4]
        val x = isFromMatch.groupValues[2].toInt()
        val y = isFromMatch.groupValues[3].toInt()
        return sequenceOf(
            Equation(
                mapOf(
                    Pair("${name1}_x", FractionalNumber.of(1)),
                    Pair("${name2}_x", FractionalNumber.of(-1))
                ),
                FractionalNumber.of(x)
            ),
            Equation(
                mapOf(
                    Pair("${name1}_y", FractionalNumber.of(1)),
                    Pair("${name2}_y", FractionalNumber.of(-1))
                ),
                FractionalNumber.of(y)
            ),
        )
    }

    val isAtMatch = IS_AT.find(line)
    if (isAtMatch != null) {
        val name = isAtMatch.groupValues[1]
        val x = isAtMatch.groupValues[2].toInt()
        val y = isAtMatch.groupValues[3].toInt()
        return sequenceOf(
            Equation(
                mapOf(Pair("${name}_x", FractionalNumber.of(1))),
                FractionalNumber.of(x)
            ),
            Equation(
                mapOf(Pair("${name}_y", FractionalNumber.of(1))),
                FractionalNumber.of(y)
            ),
        )
    }

    throw IllegalArgumentException("Unrecognised line: $line")
}