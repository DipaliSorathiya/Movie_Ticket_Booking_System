package org.example.Sevices;

import org.example.CoreClasses.Booking;
import org.example.CoreClasses.Seat;
import org.example.CoreClasses.Show;
import org.example.CoreClasses.User;
import org.example.Interfaces.ISeatLockProvider;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class BookingService {

    // stores all booking made across shows ( key = booking id)
    // changed to a thread safe concurrent map.
    private final Map<String, Booking> showBookings;
    // provider responsible for handling temporary seat locks
    private final ISeatLockProvider seatLockProvider;

    // Atomic integer to generate unique booking IDs.
    private final AtomicInteger bookingIdCounter = new AtomicInteger(1);

    public BookingService(ISeatLockProvider seatLockProvider){
        this.seatLockProvider = seatLockProvider;
        this.showBookings = new ConcurrentHashMap<>();
    }

    public Booking getBooking(final String bookingId) throws Exception {
        if(!showBookings.containsKey(bookingId)) {
            throw new Exception("No Booking exists for the ID:" +bookingId);
        }
        return showBookings.get(bookingId);
    }

    public List<Booking> getAllBooking(final Show show){
        List<Booking> response = new ArrayList<>();
        for(Booking booking:showBookings.values()){
            if(booking.getShow().equals(show)) response.add(booking);
        }
        return response;
    }

    public Booking createBooking(final User user, final Show show, final List<Seat> seats) throws Exception {
        if(isAnySeatAlreadyBooked(show,seats)) throw new Exception("Seat already Booked!!");

        seatLockProvider.lockSeats(show,seats,user);
        final String bookingId = String.valueOf(bookingIdCounter.getAndIncrement());
        final Booking newBooking = new Booking(bookingId,show,user,seats);

        // save the booking
        showBookings.put(bookingId,newBooking);
        return newBooking;

    }

    public List<Seat> getBookedSeats(final Show show){
        return getAllBooking(show).stream()
                .filter(Booking::isConfirmed)
                .map(Booking::getSeatsBooked)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private boolean isAnySeatAlreadyBooked(final Show show,final List<Seat> seats){
        final List<Seat> bookedSeats = getBookedSeats(show);
        for(Seat seat:seats){
            if(bookedSeats.contains(seat)) return true;
        }
        return false;
    }

    public void confirmBooking(final Booking booking, final User user) throws Exception {
        if(!booking.getUser().equals(user)){
            throw new Exception("Cannot confirm a booking made by another User");
        }
        // validate locks for each seat.
        for(Seat seat:booking.getSeatsBooked()) {
            if(!seatLockProvider.validateLock(booking.getShow(),seat,user)){
                throw new Exception("Acquired Lock is either invalid or has Expired");
            }
        }
        // mark booking as confirmed.
        booking.confirmBooking();
    }

}
