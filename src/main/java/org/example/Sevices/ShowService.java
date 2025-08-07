package org.example.Sevices;

import org.example.CoreClasses.Movie;
import org.example.CoreClasses.Screen;
import org.example.CoreClasses.Show;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ShowService {

    private final Map<Integer, Show> shows;  // map to hold all created shows(key = show ID)
    private final AtomicInteger showCounter;  // Counter to generae unique IDs for each show.

    // Constructor initializing the shows map and show counter.
    public ShowService() {
        this.shows = new HashMap<>();
        this.showCounter = new AtomicInteger(0);
    }

    // retrieves a show by ID, throws exception if not found.
    public Show getShow(final int showId) throws Exception {
        if(!shows.containsKey(showId)) {
            throw  new Exception("Show with ID" +showId + "not found.");
        }
        return shows.get(showId);
    }

    public Show createShow(final Movie movie, final Screen screen, final Date startTime, final Integer durationInSeconds){
        // generate a unique show id.
        int showId = showCounter.incrementAndGet();
        // create and store the new show.
        final Show show = new Show(showId,movie,screen,startTime,durationInSeconds);
        this.shows.put(showId,show);
        return show;
    }


    private List<Show> getShowsForScreen(final Screen screen) {
        final List<Show> response = new ArrayList<>();
        for(Show show:shows.values()) {
            if(show.getScreen().getScreenId() == screen.getScreenId()) {
                response.add(show);
            }
        }
        return response;
    }



}
