package com.dailydrive.ruba.repository;

import com.dailydrive.ruba.database.ParkingLocationDao;
import com.dailydrive.ruba.model.ParkingLocation;

import java.util.List;

public class ParkingLocationRepository {

    private final ParkingLocationDao parkingLocationDao;

    public ParkingLocationRepository(ParkingLocationDao parkingLocationDao) {
        this.parkingLocationDao = parkingLocationDao;
    }

    public void insert(ParkingLocation parkingLocation) {
        parkingLocationDao.insert(parkingLocation);
    }

    public void update(ParkingLocation parkingLocation) {
        parkingLocationDao.update(parkingLocation);
    }

    public void delete(ParkingLocation parkingLocation) {
        parkingLocationDao.delete(parkingLocation);
    }

    public List<ParkingLocation> getAllLocations() {
        return parkingLocationDao.getAllLocations();
    }
}