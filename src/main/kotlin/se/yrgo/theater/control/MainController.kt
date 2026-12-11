package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService
import se.yrgo.theater.util.CheckAvailabilityBackingBean

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService
) {

    @GetMapping("/helloworld")
    fun helloWorld(): String = "helloworld"

    @GetMapping("/")
    fun homePage(model: Model): String {
        @ModelAttribute("bean")
        model.addAttribute("bean", CheckAvailabilityBackingBean())
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
    ): String {
        val seat = theaterService.find(bean.selectedSeatRow, bean.selectedSeatNum)

        bean.result = when {
            seat == null -> "Seat does not exist"
            bookingService.isSeatFree(seat) -> "Seat $seat is available"
            else -> "Seat $seat is booked"
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }
}