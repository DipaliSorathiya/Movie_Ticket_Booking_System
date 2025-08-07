package org.example.Sevices;

import org.example.CoreClasses.Seat;
import org.example.CoreClasses.Show;
import org.example.Interfaces.ISeatLockProvider;

import java.util.ArrayList;
import java.util.List;

public class SeatAvailabilityService {

    // dependency for checking booked seats
    private final BookingService bookingService;
    private final ISeatLockProvider seatLockProvider;

    public SeatAvailabilityService(final BookingService bookingService,final ISeatLockProvider seatLockProvider) {
        this.bookingService = bookingService;
        this.seatLockProvider = seatLockProvider;
    }

    public List<Seat> getAvailableSeats(final Show show) {
        // get all seats for the shows screen
        final List<Seat> allSeats = show.getScreen().getSeats();
        // get the list of currenlty unavailable seats (booked or locked
        final List<Seat> unavailableSeats = getAvailableSeats(show);

        // start with all seats, and remove unavaialbe ones.
        final List<Seat> availableSeats = new ArrayList<>(allSeats);
        availableSeats.removeAll(unavailableSeats);
        return availableSeats;
    }

    private List<Seat> getUnavailableSeats(final Show show) {
        // Seats that are already booked.
        final List<Seat> unavailableSeats = bookingService.getBookedSeats(show);
        // seats that are locked being held in another user's session
        unavailableSeats.addAll(seatLockProvider.getLockedSeats(show));
        return unavailableSeats;
    }
}
