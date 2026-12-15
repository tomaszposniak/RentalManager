package com.tomek.rentalmanager;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ApartmentService {
    private List<Apartment> apartments = new ArrayList<>();

    public boolean addApartment(Apartment apartment) {
        if (findApartmentById(apartment.getId()) == null) {
            apartments.add(apartment);
            return true;
        }
        return false;
    }

    public int calculateTotalBeds() {
        int totalBeds = 0;
        for (Apartment apartment : apartments) {
            totalBeds += apartment.calculateBedsCount();
        }
        return totalBeds;
    }

    public Apartment findApartmentById(int id) {
        for (Apartment apartment : apartments) {
            if (apartment.getId() == id) {
                return apartment;
            }
        }
        return null;
    }

    public boolean removeApartmentById(int id) {
        Apartment apartment = findApartmentById(id);
        if (apartment != null) {
            return apartments.remove(apartment);
        }
        return false;
    }

    public List<Apartment> getAllApartments() {
        return new ArrayList<>(apartments);
    }

    public int calculateTotalRooms() {
        int totalRooms = 0;
        for (Apartment apartment : apartments) {
            totalRooms += apartment.calculateRoomsCount();
        }
        return totalRooms;
    }

    public boolean updateRoomBeds(int apartmentId, int roomId, int newBedsCount) {
        Apartment apartment = findApartmentById(apartmentId);
        if (apartment == null) {
            return false;
        }
        Room room = apartment.findRoomById(roomId);
        if (room == null) {
            return false;
        }
    room.setBedsCount(newBedsCount);
        return true;
    }

    public boolean updateApartment(int id, UpdateApartmentRequest updatedApartment) {
        Apartment apartment = findApartmentById(id);
        if (apartment == null) {
            return false;
        }
        apartment.setName(updatedApartment.getName());
        apartment.setFloor(updatedApartment.getFloor());
        return true;
    }


}
