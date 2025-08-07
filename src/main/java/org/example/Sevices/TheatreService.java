package org.example.Sevices;

import org.example.CommonEnums.SeatCategory;
import org.example.CoreClasses.Screen;
import org.example.CoreClasses.Seat;
import org.example.CoreClasses.Theatre;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class TheatreService {

    // maps to hold all created theatres , screens, seats
    private final Map<Integer, Theatre> theatres;
    private final Map<Integer, Screen> screens;
    private final Map<Integer, Seat> seats;

    // Atomic counters for generating unique IDs.
    private final AtomicInteger theatreCounter;
    private final AtomicInteger screenCounter;
    private final AtomicInteger seatCounter;

    // Constructor initilizing all maps and counters
    public TheatreService() {
        this.theatres = new HashMap<>();
        this.screens = new HashMap<>();
        this.seats = new HashMap<>();
        this.theatreCounter = new AtomicInteger(0);
        this.screenCounter = new AtomicInteger(0);
        this.seatCounter = new AtomicInteger(0);

    }

    // retrieves a seat by ID, throws exception if not found.
    public Seat getSeat(final int seatId) throws Exception {
        if(!seats.containsKey(seatId)) {
            throw new Exception("Seat with ID"+seatId + "not found.");
        }
        return seats.get(seatId);
    }

    public Theatre getTheatre(final int theatreId) throws Exception {
        if(!theatres.containsKey(theatreId)){
            throw  new Exception("Theatre with ID"+theatreId + "not found.");
        }
        return theatres.get(theatreId);
    }

    public Screen getScreen(final int screenId) throws Exception {
        if(!screens.containsKey(screenId)) {
            throw new Exception("Screen with ID" + screenId + "not found.");
        }
        return screens.get(screenId);
    }

    // creates a new theatre with unique id and stores it
    public Theatre createTheatre(final String theatreName) {
        int theatreId = theatreCounter.incrementAndGet();
        Theatre theatre = new Theatre(theatreId,theatreName);
        theatres.put(theatreId,theatre);
        return theatre;
    }

    // create a new Screen in the given theatre and links it
    public Screen createScreenInTheatre(final String screenName, final Theatre theatre){
        Screen screen = createScreen(screenName,theatre);
        theatre.addScreen(screen);
        return screen;
    }

    private Screen createScreen(final String screenName, final Theatre theatre) {
        int screenId = screenCounter.incrementAndGet();
        Screen screen = new Screen(screenId,screenName,theatre);
        screens.put(screenId,screen);
        return screen;
    }

    // Creates a new seat in the given screen and stores it
    public Seat createSeatInScreen(final Integer rowNo, SeatCategory seatCategory, final Screen screen) {
        int seatId = seatCounter.incrementAndGet(); // Generate unique seat ID
        Seat seat = new Seat(seatId, rowNo, seatCategory);
        seats.put(seatId, seat); // Store seat in map
        screen.addSeat(seat); // Link seat to screen
        return seat;
    }

}
