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
        Apartment apartment1 = new Apartment(1, "Mieszkanie 1", "Parter");
        Apartment apartment2 = new Apartment(2, "Mieszkanie 2", "Parter");
        Apartment apartment3 = new Apartment(3, "Mieszkanie 3", "Piętro");
        Apartment apartment4 = new Apartment(4, "Mieszkanie 4", "Poddasze");
        apartmentService.addApartment(apartment1);
        apartmentService.addApartment(apartment2);
        apartmentService.addApartment(apartment3);
        apartmentService.addApartment(apartment4);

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

    }
}