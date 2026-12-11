package se.yrgo.theater.control

import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService
import se.yrgo.theater.util.CheckAvailabilityBackingBean

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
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
        bean.result = try {
            val seat = theaterService.find(bean.selectedSeatRow, bean.selectedSeatNum)
            if (bookingService.isSeatFree(seat)) "Seat $seat is available"
            else "Seat $seat is booked"
        } catch (e: EmptyResultDataAccessException) {
            "Seat ${bean.selectedSeatRow}-${bean.selectedSeatNum} not found. Run /bootstrap first."
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {
        //Check to see if data is already inserted
        if (seatRepository.count() == 0L) {
            seatRepository.saveAll(theaterService.seats)
        }
        return homePage(model)
    }
}