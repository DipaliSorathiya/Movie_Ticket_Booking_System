package org.example.ConcreteLockProviders;

import org.example.CoreClasses.Seat;
import org.example.CoreClasses.SeatLock;
import org.example.CoreClasses.Show;
import org.example.CoreClasses.User;
import org.example.Interfaces.ISeatLockProvider;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class SeatLockProvider implements ISeatLockProvider {

    private final Integer lockTimeout;
    private final Map<Show, Map<Seat, SeatLock>> locks;

    public SeatLockProvider(Integer lockTimeout){
        this.locks = new ConcurrentHashMap<>();
        this.lockTimeout = lockTimeout;
    }

    @Override
    public void lockSeats(Show show, List<Seat> seats, User user) throws Exception {
        // get or initialize the seat lock map for this show.
        Map<Seat,SeatLock> seatLocks = locks.computeIfAbsent(show,s -> new ConcurrentHashMap<>());
        synchronized (seatLocks) {
            // check if any of the requested seats is already locked and the lock is still valid.
            for(Seat seat:seats){
                if(seatLocks.containsKey(seat)){
                    SeatLock existingLock = seatLocks.get(seat);
                    if(!existingLock.isLockExpired()){
                        throw  new Exception("Seat" + seat.getSeatId() + "is already locked.");
                    }
                }
            }
            Date now = new Date();
            for(Seat seat:seats){
                SeatLock lock = new SeatLock(seat,show,lockTimeout,now,user);
                seatLocks.put(seat,lock);
            }
        }

    }

    @Override
    public void unlockSeats(Show show, List<Seat> seats, User user) {
            Map<Seat,SeatLock> seatLocks = locks.get(show);
            if(seatLocks ==null) return;
            synchronized (seatLocks) {
                for(Seat seat:seats){
                    SeatLock lock = seatLocks.get(seat);
                    if(lock !=null && lock.getLockedBy().equals(user)){
                        seatLocks.remove(seat);
                    }
                }
            }
    }

    @Override
    public boolean validateLock(Show show, Seat seat, User user) {
        Map<Seat,SeatLock> seatLocks = locks.get(show);
        if(seatLocks == null) return false;
        synchronized (seatLocks) {
            SeatLock lock = seatLocks.get(seat);
            return lock!=null && !lock.isLockExpired() && lock.getLockedBy().equals(user);
        }
    }

    @Override
    public List<Seat> getLockedSeats(Show show) {
        Map<Seat,SeatLock> seatLocks = locks.get(show);
        if(seatLocks == null){
            return Collections.emptyList();
        }
        synchronized (seatLocks) {
            return seatLocks.entrySet().stream()
                    .filter(entry -> !entry.getValue().isLockExpired())
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }
    }
}
