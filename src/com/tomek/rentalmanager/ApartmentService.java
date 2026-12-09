package com.tomek.rentalmanager;

import java.util.ArrayList;
import java.util.List;

public class ApartmentService {
    private List<Apartment> apartments = new ArrayList<>();

    public void addApartment(Apartment apartment) {
        apartments.add(apartment);
    }

    public int calculateTotalBeds() {
        int totalBeds = 0;
        for (Apartment apartment : apartments) {
            totalBeds += apartment.getBedsCount();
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

    public boolean updateApartmentBeds(int id, int newBedsCount) {
        Apartment apartment = findApartmentById(id);
        if (apartment != null) {
            apartment.setBedsCount(newBedsCount);
            return true;
        }
        return false;
    }
}
