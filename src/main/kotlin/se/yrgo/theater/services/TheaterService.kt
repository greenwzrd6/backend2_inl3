package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.domain.Seat
import java.math.BigDecimal

@Service
class TheaterService(private val seatRepository: SeatRepository) {
    private val hiddenSeats = mutableListOf<Seat>()

    val seats: List<Seat>
        get() = hiddenSeats.toList()

    init {
        for (seatRow in 'A'..'O') {
            for (seatNum in 1..36) {
                hiddenSeats.add(
                    Seat(
                        seatRow,
                        seatNum,
                        getPrice(seatRow, seatNum),
                        getDescription(seatRow, seatNum)
                    )
                )
            }
        }
    }

    fun find(seatRow: Char, seatNum: Int): Seat {
        return seatRepository.findBySeatRowAndSeatNum(seatRow, seatNum)
    }

    private fun getPrice(seatRow: Char, seatNum: Int): BigDecimal {
        return when {
            seatRow >= 'N' -> BigDecimal.valueOf(14.50)
            seatNum !in 4..<34 -> BigDecimal.valueOf(16.50)
            seatRow == 'A' -> BigDecimal.valueOf(21.00)
            else -> BigDecimal.valueOf(18.00)
        }
    }

    private fun getDescription(seatRow: Char, seatNum: Int): String {
        return when {
            seatRow == 'O' -> "Back Row"
            seatRow == 'N' -> "Cheaper Seat"
            seatNum !in 4..<34 -> "Restricted View"
            seatRow <= 'B' -> "Best View"
            else -> "Standard Seat"
        }
    }

}