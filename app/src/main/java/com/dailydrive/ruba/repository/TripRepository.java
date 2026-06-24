package com.dailydrive.ruba.repository;

import com.dailydrive.ruba.database.TripDao;
import com.dailydrive.ruba.model.TripEntity;

import java.util.List;

public class TripRepository {

    private final TripDao tripDao;

    public TripRepository(TripDao tripDao) {
        this.tripDao = tripDao;
    }

    public void insertTrip(TripEntity trip) {
        tripDao.insertTrip(trip);
    }

    public void deleteTrip(TripEntity trip) {
        tripDao.deleteTrip(trip);
    }

    public List<TripEntity> getAllTrips() {
        return tripDao.getAllTrips();
    }

    public List<TripEntity> getTripsForLastWeek(long startDate) {
        return tripDao.getTripsForLastWeek(startDate);
    }
}