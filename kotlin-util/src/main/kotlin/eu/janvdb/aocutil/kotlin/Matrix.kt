package eu.janvdb.aocutil.kotlin

open class Matrix<T> protected constructor(val width: Int, val height: Int, val values: MutableList<T>) {
    fun get(row: Int, col: Int) = values[row * width + col]
    fun set(row: Int, col: Int, value: T) {
        values[row * width + col] = value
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

    override fun toString(): String {
        val result = StringBuilder()
        for (row in 0 until height) {
            result.append("[ ")
            for (col in 0 until width) {
                if(col!=0) result.append(" | ")
                val value = get(row, col)!!
                result.append(String.format("%4s", value.toString()))
            }
            result.append("]\n")
        }
        return result.toString()
    }

    companion object {
        fun <T> of(width: Int, height: Int, initialValue: T): Matrix<T> {
            return Matrix(width, height, MutableList(width * height) { initialValue })
        }
    }
}