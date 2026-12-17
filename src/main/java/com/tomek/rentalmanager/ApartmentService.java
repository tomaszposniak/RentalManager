package com.tomek.rentalmanager;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ApartmentService {
    private final ApartmentRepository apartmentRepository;
        public ApartmentService(ApartmentRepository apartmentRepository) {
            this.apartmentRepository = apartmentRepository;
    }

    public boolean addApartment(Apartment apartment) {
        if (findApartmentById(apartment.getId()) == null) {
            apartmentRepository.save(apartment);
            return true;
        }
        return false;
    }

    public void saveApartment(Apartment apartment) {
        apartmentRepository.save(apartment);
    }

    public int calculateTotalBeds() {
        int totalBeds = 0;
        for (Apartment apartment : apartmentRepository.findAll()) {
            totalBeds += apartment.calculateBedsCount();
        }
        return totalBeds;
    }

    public Apartment findApartmentById(int id) {
        return apartmentRepository.findById(id).orElse(null);
    }

    public boolean removeApartmentById(int id) {
        Apartment apartment = findApartmentById(id);
        if (apartment != null) {
            apartmentRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Apartment> getAllApartments() {
        return apartmentRepository.findAll();
    }

    public int calculateTotalRooms() {
        int totalRooms = 0;
        for (Apartment apartment : apartmentRepository.findAll()) {
            totalRooms += apartment.calculateRoomsCount();
        }
        return totalRooms;
    }

    public boolean updateRoomBeds(int apartmentId, int roomId, int newBedsCount) {
        if (newBedsCount < 1) {
            throw new IllegalArgumentException(
                    "Liczba łóżek musi wynosić co najmniej 1"
            );
        }
        Apartment apartment = findApartmentById(apartmentId);
        if (apartment == null) {
            return false;
        }
        Room room = apartment.findRoomById(roomId);
        if (room == null) {
            return false;
        }
        room.setBedsCount(newBedsCount);
        apartmentRepository.save(apartment);

        return true;
    }

    public boolean updateApartment(int id, UpdateApartmentRequest updatedApartment) {
        Apartment apartment = findApartmentById(id);
        if (apartment == null) {
            return false;
        }
        apartment.setName(updatedApartment.getName());
        apartment.setFloor(updatedApartment.getFloor());
        apartmentRepository.save(apartment);
        return true;
    }

}
