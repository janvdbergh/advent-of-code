package eu.janvdb.aocutil.kotlin

import eu.janvdb.aocutil.kotlin.point2d.Direction
import eu.janvdb.aocutil.kotlin.point2d.Point2D

data class CellIndex(val row: Int, val col: Int) {
    fun move(direction: Direction): CellIndex {
        return when (direction) {
            Direction.N -> CellIndex(row - 1, col)
            Direction.S -> CellIndex(row + 1, col)
            Direction.E -> CellIndex(row, col + 1)
            Direction.W -> CellIndex(row, col - 1)
        }
    }

    fun toPoint2D() = Point2D(col, row)
}

open class Matrix<T> internal constructor(val width: Int, val height: Int, open val values: List<T>) {
    operator fun get(row: Int, col: Int): T {
        if (row < 0 || col < 0 || row >= height || col >= width) throw IndexOutOfBoundsException()
        return values[row * width + col]
    }

    operator fun get(index: CellIndex) = get(index.row, index.col)

    operator fun get(point: Point2D) = this[point.y, point.x]

    fun cells() = indices().map { Pair(it, this[it]) }

    fun indices(): Sequence<CellIndex> = (0..<height).asSequence()
        .flatMap { row -> (0..<width).asSequence().map { col -> CellIndex(row, col) } }

    fun getOrDefault(row: Int, col: Int, defaultValue: T): T {
        if (row < 0 || col < 0 || row >= height || col >= width) return defaultValue
        return values[row * width + col]
    }

    fun getOrDefault(index: CellIndex, defaultValue: T) = getOrDefault(index.row, index.col, defaultValue)

    fun toMutableMatrix(): MutableMatrix<T> {
        return MutableMatrix(width, height, values.toMutableList())
    }

    fun updateWith(updateFn: (matrix: MutableMatrix<T>) -> Unit): Matrix<T> {
        val mutableMatrix = toMutableMatrix()
        updateFn(mutableMatrix)
        return mutableMatrix
    }

    override fun toString(): String {
        val result = StringBuilder()
        for (row in 0 until height) {
            result.append("[ ")
            for (col in 0 until width) {
                if (col != 0) result.append(" | ")
                val value = get(row, col)!!
                result.append(String.format("%4s", value.toString()))
            }
            result.append("]\n")
        }
        return result.toString()
    }

    fun <U> map(mapFunction: (t: T) -> U) = Matrix(width, height, values.map(mapFunction))

    companion object {
        fun <T> of(width: Int, height: Int, initialValue: T): Matrix<T> {
            return Matrix(width, height, List(width * height) { initialValue })
        }

        fun <T> of(values: List<List<T>>): Matrix<T> {
            val height = values.size
            val width = values[0].size

            if (!values.all { it.size == width }) {
                throw IllegalArgumentException("Not all rows have the same size")
            }

            return Matrix(width, height, values.flatten())
        }
    }
}

class MutableMatrix<T> internal constructor(width: Int, height: Int, override val values: MutableList<T>) :
    Matrix<T>(width, height, values) {
    operator fun set(row: Int, col: Int, value: T) {
        if (row < 0 || col < 0 || row >= height || col >= width) throw IndexOutOfBoundsException()
        values[row * width + col] = value
    }

    operator fun set(index: CellIndex, value: T) {
        set(index.row, index.col, value)
    }

    fun swapRows(row1: Int, row2: Int) {
        if (row1 == row2) return
        for (col in 0 until width) {
            val temp = get(row1, col)
            set(row1, col, get(row2, col))
            set(row2, col, temp)
        }
    }

    fun swapColumns(col1: Int, col2: Int) {
        if (col1 == col2) return
        for (row in 0 until height) {
            val temp = get(row, col1)
            set(row, col1, get(row, col2))
            set(row, col2, temp)
        }
    }

    fun updateRow(row: Int, operation: (T) -> T) {
        for (col in 0 until width) {
            set(row, col, operation(get(row, col)))
        }
    }

    companion object {
        fun <T> of(width: Int, height: Int, initialValue: T): MutableMatrix<T> {
            return Matrix(width, height, MutableList(width * height) { initialValue }).toMutableMatrix()
        }

        fun <T> of(values: List<List<T>>): MutableMatrix<T> {
            return Matrix.of(values).toMutableMatrix()
        }
    }
}