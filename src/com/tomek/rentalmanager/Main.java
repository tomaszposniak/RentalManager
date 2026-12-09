package com.tomek.rentalmanager;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        Apartment apartment1 = new Apartment(1, "Mieszkanie 1", "Parter");
        Room room1 = new Room(1, "Pokój 1", 4);
        Apartment apartment2 = new Apartment(2, "Mieszkanie 2", "Parter");
        Room room2 = new Room(2, "Duży", 4);
        Room room3 = new Room(3, "Mały", 2);
        Apartment apartment3 = new Apartment(3, "Mieszkanie 3", "Piętro");
        Room room4 = new Room(4, "Większy", 4);
        Room room5 = new Room(5, "Mniejszy", 3);
        Apartment apartment4 = new Apartment(4, "Mieszkanie 4", "Poddasze");
        Room room6 = new Room(6, "Skośny", 4);

        ApartmentService apartmentService = new ApartmentService();
        apartmentService.addApartment(apartment1);
        apartment1.addRoom(room1);
        apartmentService.addApartment(apartment2);
        apartment2.addRoom(room2);
        apartment2.addRoom(room3);
        apartmentService.addApartment(apartment3);
        apartment3.addRoom(room4);
        apartment3.addRoom(room5);
        apartmentService.addApartment(apartment4);
        apartment4.addRoom(room6);

        List<Apartment> apartments = apartmentService.getAllApartments();

        for (Apartment apartment : apartments) {
            System.out.println("ID: " + apartment.getId());
            System.out.println("Nazwa: " + apartment.getName());
            System.out.println("Piętro: " + apartment.getFloor());
            for (Room room : apartment.getRooms()) {
                System.out.println("Pokój: " + room.getName());
                System.out.println("Liczba łóżek: " + room.getBedsCount());
            }
            System.out.println("Liczba pokoi: " + apartment.calculateRoomsCount());
            System.out.println("Liczba łóżek: " + apartment.calculateBedsCount());
            System.out.println();
        }

        int totalBeds = apartmentService.calculateTotalBeds();
        System.out.println("Total Beds: " + totalBeds);

        int totalRooms = apartmentService.calculateTotalRooms();
        System.out.println("Total Rooms: " + totalRooms);
    }
    }

