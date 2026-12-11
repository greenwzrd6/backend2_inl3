package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat

@Service
class TheaterService {
    private val hiddenSeats = mutableListOf<Seat>()

    val seats: List<Seat>
        get() = hiddenSeats.toList()

    init {
        for (row in 'A'..'O') {
            for (num in 1..36) {
                hiddenSeats.add(
                    Seat(
                        row,
                        num,
                        getPrice(row, num),
                        getDescription(row, num)
                    )
                )
            }
        }
    }

    private fun getPrice(row: Char, num: Int): Double {
        return when {
            row >= 'N' -> 14.50
            num !in 4..<34 -> 16.50
            row == 'A' -> 21.0
            else -> 18.0
        }
    }

    private fun getDescription(row: Char, num: Int): String {
        return when {
            row == 'O' -> "Back Row"
            row == 'N' -> "Cheaper Seat"
            num !in 4..<34 -> "Restricted View"
            row <= 'B' -> "Best View"
            else -> "Standard Seat"
        }
    }

    fun find(row: Char, num: Int): Seat? {
        return hiddenSeats.firstOrNull { it.row == row && it.num == num }
    }
}