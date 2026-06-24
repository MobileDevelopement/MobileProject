package com.dailydrive.ruba.viewmodel;

import androidx.lifecycle.ViewModel;

import com.dailydrive.ruba.model.TripEntity;
import com.dailydrive.ruba.repository.TripRepository;

import java.util.List;

public class TripViewModel extends ViewModel {

    private final TripRepository repository;

    public TripViewModel(TripRepository repository) {
        this.repository = repository;
    }

    public void insertTrip(TripEntity trip) {
        repository.insertTrip(trip);
    }

    public void deleteTrip(TripEntity trip) {
        repository.deleteTrip(trip);
    }

    public List<TripEntity> getAllTrips() {
        return repository.getAllTrips();
    }

    public List<TripEntity> getTripsForLastWeek(long startDate) {
        return repository.getTripsForLastWeek(startDate);
    }
}