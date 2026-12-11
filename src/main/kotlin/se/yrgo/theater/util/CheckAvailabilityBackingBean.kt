package se.yrgo.theater.util

class CheckAvailabilityBackingBean {
    val seatRows = 'A'..'O'
    val seatNums = 1..36
    var selectedSeatNum: Int = 1
    var selectedSeatRow: Char = 'A'
    var result: String = ""
}