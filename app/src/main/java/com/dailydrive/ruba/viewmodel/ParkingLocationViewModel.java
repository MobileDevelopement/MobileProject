package com.dailydrive.ruba.viewmodel;

import androidx.lifecycle.ViewModel;

import com.dailydrive.ruba.model.ParkingLocation;
import com.dailydrive.ruba.repository.ParkingLocationRepository;

import java.util.List;

public class ParkingLocationViewModel extends ViewModel {

    private final ParkingLocationRepository repository;

    public ParkingLocationViewModel(ParkingLocationRepository repository) {
        this.repository = repository;
    }

    public void insert(ParkingLocation parkingLocation) {
        repository.insert(parkingLocation);
    }

    public void update(ParkingLocation parkingLocation) {
        repository.update(parkingLocation);
    }

    public void delete(ParkingLocation parkingLocation) {
        repository.delete(parkingLocation);
    }

    public List<ParkingLocation> getAllLocations() {
        return repository.getAllLocations();
    }
}