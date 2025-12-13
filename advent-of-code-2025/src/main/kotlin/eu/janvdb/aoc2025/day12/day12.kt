package eu.janvdb.aoc2025.day12

import eu.janvdb.aocutil.kotlin.readGroupedLines

//const val FILENAME = "input12-test.txt"
const val FILENAME = "input12.txt"

const val PACKAGE_HEIGHT = 3
const val PACKAGE_WIDTH = 3

fun main() {
    val groupedLines = readGroupedLines(2025, FILENAME)
    val packages = groupedLines.dropLast(1).map { it.drop(1) }.map(Package::parse)
    val problems = groupedLines.last().map(Problem::parse)

    problems.groupingBy { hasSolution(packages, it) }
        .eachCount()
        .forEach { (outcome, number) -> println("$outcome: $number") }
}

fun hasSolution(packages: List<Package>, problem: Problem): Boolean? {
    val packagesToFit = problem.requiredPackages.flatMapIndexed { index, number -> (0 until number).map { packages[index] } }

    // Edge cases: not enough pixels
    val pixelsToFit = packagesToFit.sumOf { it.numberOfPixels }
    val availablePixels = problem.width * problem.height
    if (pixelsToFit > availablePixels) return false

    // Edge cases: trivial fit
    val maxHeight = PACKAGE_HEIGHT
    val maxWidth = PACKAGE_WIDTH
    val numberOfPackages = packagesToFit.size
    val packagesHorizontal = problem.width / maxWidth
    val packagesVertical = problem.height / maxHeight
    if (packagesHorizontal * packagesVertical >= numberOfPackages) return true

    return null // only consider edge cases now
}

data class Package(val numberOfPixels: Int) {
    companion object {
        fun parse(lines: List<String>): Package {
            val numberOfPixels = (0 until PACKAGE_HEIGHT)
                .sumOf { y -> (0 until PACKAGE_WIDTH).count { x -> lines[y][x] == '#' } }
            return Package(numberOfPixels)
        }
    }
}

data class Problem(val width: Int, val height: Int, val requiredPackages: List<Int>) {
    companion object {
        fun parse(line: String): Problem {
            val parts = line.split(": ")
            val parts1 = parts[0].split("x")
            val width = parts1[0].toInt()
            val height = parts1[1].toInt()
            val requiredPackages = parts[1].split(" ").map { it.trim().toInt() }
            return Problem(width, height, requiredPackages)
        }
    }
}
