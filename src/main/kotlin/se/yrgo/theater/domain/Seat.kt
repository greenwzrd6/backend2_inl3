package se.yrgo.theater.domain

class Seat(
    val row: Char,
    val num: Int,
    val price: Double,
    val description: String
) {
    override fun toString(): String = "$row-$num, $$price, ($description)"
}