package com.tomek.rentalmanager;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ApartmentService apartmentService;
    public DataInitializer(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
    }

    @Override
    public void run(String... args) throws Exception {
        Apartment existingApartment = apartmentService.findApartmentById(1);
        if (existingApartment != null) {
            if (existingApartment.getRooms().isEmpty()) {
                existingApartment.addRoom(new Room(1, "Pokój 1", 4));
                apartmentService.saveApartment(existingApartment);
            }
        }
        Apartment existingApartment2 = apartmentService.findApartmentById(2);
        if (existingApartment2 != null) {
            if (existingApartment2.getRooms().isEmpty()) {
                existingApartment2.addRoom(new Room(2, "Pokój 2", 4));
                existingApartment2.addRoom(new Room(3, "Pokój 3", 2));
                apartmentService.saveApartment(existingApartment2);
            }
        }
        Apartment existingApartment3 = apartmentService.findApartmentById(3);
        if (existingApartment3 != null) {
            if (existingApartment3.getRooms().isEmpty()) {
                existingApartment3.addRoom(new Room(4, "Pokój 4", 4));
                existingApartment3.addRoom(new Room(5, "Pokój 5", 3));
                apartmentService.saveApartment(existingApartment3);
            }
        }
        Apartment existingApartment4 = apartmentService.findApartmentById(4);
        if (existingApartment4 != null) {
            if (existingApartment4.getRooms().isEmpty()) {
                existingApartment4.addRoom(new Room(6, "Pokój 6", 4));
                apartmentService.saveApartment(existingApartment4);
            }
        }


        Apartment apartment1 = new Apartment(1, "Mieszkanie 1", "Parter");
        Apartment apartment2 = new Apartment(2, "Mieszkanie 2", "Parter");
        Apartment apartment3 = new Apartment(3, "Mieszkanie 3", "Piętro");
        Apartment apartment4 = new Apartment(4, "Mieszkanie 4", "Poddasze");

        Room room1 = new Room(1, "Pokój 1", 4);
        Room room2 = new Room(2, "Pokój 2", 4);
        Room room3 = new Room(3, "Pokój 3", 2);
        Room room4 = new Room(4, "Pokój 4", 4);
        Room room5 = new Room(5, "Pokój 5", 3);
        Room room6 = new Room(6, "Pokój 6", 4);
        apartment1.addRoom(room1);
        apartment2.addRoom(room2);
        apartment2.addRoom(room3);
        apartment3.addRoom(room4);
        apartment3.addRoom(room5);
        apartment4.addRoom(room6);

        apartmentService.addApartment(apartment1);
        apartmentService.addApartment(apartment2);
        apartmentService.addApartment(apartment3);
        apartmentService.addApartment(apartment4);

    }
}