package eu.janvdb.aocutil.kotlin

class FractionalNumber private constructor(val nominator: Long, val denominator: Long) {
    operator fun plus(other: FractionalNumber) =
        of(nominator * other.denominator + other.nominator * denominator, denominator * other.denominator)

    operator fun minus(other: FractionalNumber) =
        of(nominator * other.denominator - other.nominator * denominator, denominator * other.denominator)

    operator fun times(other: FractionalNumber) =
        of(nominator * other.nominator, denominator * other.denominator)

    operator fun div(other: FractionalNumber) =
        of(nominator * other.denominator, denominator * other.nominator)

    override fun toString() = if (denominator == 1L) "$nominator" else "$nominator/$denominator"

    override fun equals(other: Any?): Boolean {
        return other is FractionalNumber && other.nominator == nominator && other.denominator == denominator
    }

    override fun hashCode(): Int {
        return nominator.hashCode() * 31 + denominator.hashCode()
    }

    companion object {
        val ZERO = FractionalNumber(0L, 1L)
        val ONE = FractionalNumber(1L, 1L)

        fun of(nominator: Long, denominator: Long): FractionalNumber {
            val gcd = gcd(nominator, denominator)
            return FractionalNumber(nominator / gcd, denominator / gcd)
        }

        fun of(value: Long) = FractionalNumber(value, 1)
        fun of(value: Int) = FractionalNumber(value.toLong(), 1)
    }
}