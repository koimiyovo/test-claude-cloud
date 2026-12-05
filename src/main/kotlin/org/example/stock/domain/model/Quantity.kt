package org.example.stock.domain.model

@JvmInline
value class Quantity(val value: Int) : Comparable<Quantity> {
    init {
        require(value >= 0) { "Une quantité ne peut pas être négative" }
    }

    operator fun plus(other: Quantity) = Quantity(value + other.value)
    operator fun minus(other: Quantity) = Quantity(value - other.value)
    override fun compareTo(other: Quantity) = value.compareTo(other.value)

    companion object {
        val ZERO = Quantity(0)
    }
}
