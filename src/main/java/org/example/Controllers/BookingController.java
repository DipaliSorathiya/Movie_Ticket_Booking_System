package org.example.Controllers;

import org.example.CoreClasses.Seat;
import org.example.CoreClasses.Show;
import org.example.CoreClasses.User;
import org.example.Sevices.BookingService;
import org.example.Sevices.ShowService;
import org.example.Sevices.TheatreService;

import java.util.ArrayList;
import java.util.List;

public class BookingController {

    private final ShowService showService;
    private final BookingService bookingService;
    private final TheatreService theatreService;

    public BookingController(final ShowService showService, final BookingService bookingService,final TheatreService theatreService){
        this.showService = showService;
        this.bookingService  = bookingService;
        this.theatreService = theatreService;
    }

    public String createBooking(final User user, final int showId, final List<Integer> seatIds) throws Exception {

        final Show show = showService.getShow(showId);
        final List<Seat> seats = new ArrayList<>();
        for(Integer seatsId:seatIds) {
            Seat seat = theatreService.getSeat(seatsId);
            seats.add(seat);
        }
        return bookingService.createBooking(user,show,seats).getId();
    }
}
