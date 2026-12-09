package com.tomek.rentalmanager;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        Apartment apartment1 = new Apartment(1, "Mieszkanie 1", "Parter", 1, 4);
        Apartment apartment2 = new Apartment(2, "Mieszkanie 2", "Parter", 2, 6);
        Apartment apartment3 = new Apartment(3, "Mieszkanie 3", "Piętro", 2, 7);
        Apartment apartment4 = new Apartment(4, "Mieszkanie 4", "Poddasze", 1, 4);

        ApartmentService apartmentService = new ApartmentService();
        apartmentService.addApartment(apartment1);
        apartmentService.addApartment(apartment2);
        apartmentService.addApartment(apartment3);
        apartmentService.addApartment(apartment4);

        List<Apartment> apartments = apartmentService.getAllApartments();

        for (Apartment apartment : apartments) {
            System.out.println("ID: " + apartment.getId());
            System.out.println("Nazwa: " + apartment.getName());
            System.out.println("Piętro: " + apartment.getFloor());
            System.out.println("Liczba pokoi: " + apartment.getRoomsCount());
            System.out.println("Liczba łóżek: " + apartment.getBedsCount());
        }
        System.out.println();

        boolean removed = apartmentService.removeApartmentById(99);
        if (removed == true) {
            System.out.println("Apartment was removed");
        }  else {
            System.out.println("Apartment was NOT removed");
        }

        Apartment foundApartment = apartmentService.findApartmentById(3);
        if (foundApartment != null) {
            System.out.println("Apartment found: " + foundApartment.getName());
        } else {
            System.out.println("Apartment not found");
        }

        int totalBeds = apartmentService.calculateTotalBeds();
        System.out.println("Total Beds: " + totalBeds);
    }
    }

