package eu.janvdb.aocutil.kotlin

import kotlin.collections.asSequence
import kotlin.collections.forEachIndexed

data class GaussJordanSolver(val equations: List<Equation>) {
    val names = equations.asSequence().flatMap { it.coefficients.keys }.toSortedSet()

    fun solve(): Map<String, FractionalNumber> {
        val nameMapping = names.mapIndexed { index, name -> Pair(name, index) }.toMap().toMutableMap()
        val matrix = createGaussianMatrix(nameMapping)

        var currentRow = 0
        while (currentRow < equations.size) {
            var swapRow = currentRow
            while (swapRow < equations.size && matrix.get(swapRow, currentRow) == FractionalNumber.ZERO) swapRow++
            if (swapRow != equations.size) {
                matrix.swapRows(currentRow, swapRow)
            } else {
                var swapColumn = currentRow
                while (swapColumn < nameMapping.size && matrix.get(currentRow, swapColumn) == FractionalNumber.ZERO) swapColumn++
                if (swapColumn == nameMapping.size) break

                val name1 = nameMapping.filter { it.value == currentRow }.keys.first()
                val name2 = nameMapping.filter { it.value == swapColumn }.keys.first()
                nameMapping[name1] = swapColumn
                nameMapping[name2] = currentRow

                matrix.swapColumns(currentRow, swapColumn)
            }

            val value = matrix.get(currentRow, currentRow)
            matrix.updateRow(currentRow) { it / value }

            for (row in equations.indices) {
                if (row == currentRow) continue
                val pivotValue = matrix.get(row, currentRow)
                if (pivotValue == FractionalNumber.ZERO) continue
                for (col in currentRow until nameMapping.size + 1) {
                    matrix.set(row, col, matrix.get(row, col) - pivotValue * matrix.get(currentRow, col))
                }
            }

            currentRow++
        }

        return nameMapping
            .filter { it.value < currentRow }
            .map { Pair(it.key, matrix.get(it.value, nameMapping.size)) }
            .toMap()
    }

    private fun createGaussianMatrix(nameMapping: Map<String, Int>): Matrix<FractionalNumber> {
        val matrix = Matrix.of(names.size + 1, equations.size, FractionalNumber.of(0))
        equations.forEachIndexed { index, (val coefficients, val value) ->
            coefficients.forEach { (key, value) -> matrix.set(index, nameMapping[key]!!, value) }
            matrix.set(index, names.size, value)
        }
        return matrix
    }
}

data class Equation(val coefficients: Map<String, FractionalNumber>, val value: FractionalNumber)