package org.example.CoreClasses;

import java.util.ArrayList;
import java.util.List;

public class Screen {

    private  final int id;
    private final String name;
    private final Theatre threatre;
    private final List<Seat> seats;

    public Screen(final int id,final String name,final Theatre theatre){
        this.id = id;
        this.name = name;
        this.threatre = theatre;
        this.seats = new ArrayList<>();
    }

    public void addSeat(final Seat seat){
        this.seats.add(seat);
    }

    public int getScreenId(){
        return id;
    }
    public List<Seat> getSeats() {
        return seats;
    }

    public Theatre getThreatre() {
        return threatre;
    }
}
