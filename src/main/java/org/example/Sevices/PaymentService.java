package org.example.Sevices;

import org.example.CoreClasses.Booking;
import org.example.CoreClasses.User;
import org.example.Interfaces.PaymentStrategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PaymentService {

    Map<Booking , Integer> bookingFailures;

    private final PaymentStrategy paymentStrategy;
    private BookingService bookingService;

    public PaymentService(PaymentStrategy paymentStrategy,BookingService bookingService){
        this.bookingFailures = new ConcurrentHashMap<>();
        this.paymentStrategy = paymentStrategy;
        this.bookingService = bookingService;
    }

    // called when payment fails for a booking attempt.
    public void processPaymentFailed(final String bookingId,final User user) throws Exception {
        Booking booking = bookingService.getBooking(bookingId);
        if(!booking.getUser().equals(user)){
            throw new Exception("Only the booking owner can report payment failure!!");
        }
        // initialize failure count for the booking if its the first failure
        if(!bookingFailures.containsKey(booking)) bookingFailures.put(booking,0);
        // increment failure count
        final Integer currentFailuresCount = bookingFailures.get(booking);
        final Integer newFailureCount = currentFailuresCount +1;
        bookingFailures.put(booking,newFailureCount);
        System.out.println("Could not process the payment for Booking with Id:"+bookingId);
    }

    public void processPayment(final String bookingId,final User user) throws Exception {
        if(paymentStrategy.processPayment()){
            bookingService.confirmBooking(bookingService.getBooking(bookingId),user);
        }
        else {
            processPaymentFailed(bookingId,user);
        }
    }

}
