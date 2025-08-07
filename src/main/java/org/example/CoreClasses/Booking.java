package org.example.CoreClasses;

import java.util.List;

import org.example.CommonEnums.BookingStatus;


public class Booking {

    private final String id;
    private final Show show;
    private final List<Seat> seatsBooked;
    private final User user;
    private BookingStatus bookingStatus;

    public Booking(final String id,final Show show,final User user,final List<Seat> seatsBooked){
        this.id = id;
        this.show = show;
        this.seatsBooked = seatsBooked;
        this.user = user;
        this.bookingStatus = BookingStatus.CREATED;
    }

    public boolean isConfirmed() {
        return this.bookingStatus == BookingStatus.CONFIRMED;
    }

    public void confirmBooking() throws Exception {
        if(this.bookingStatus != BookingStatus.CREATED){
            throw new Exception("Can not confirm a booking that is not in the created state.");
        }
        this.bookingStatus = BookingStatus.CONFIRMED;
    }

    public void expireBooking() throws Exception {
        if(this.bookingStatus != BookingStatus.CREATED){
            throw new Exception("Cannot expire a booking that is not in the Created state.");
        }
        this.bookingStatus = BookingStatus.EXPIRED;
    }

    public String getId(){
        return id;
    }

     public Show getShow(){return show;}

    public List<Seat> getSeatsBooked() {
        return seatsBooked;
    }

    public User getUser(){
        return user;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }


}
