package com.tomek.rentalmanager;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // 1. Tworzymy mieszkania
        Apartment apartment1 = new Apartment(1, "Mieszkanie 1", "Parter");
        Apartment apartment2 = new Apartment(2, "Mieszkanie 2", "Parter");
        Apartment apartment3 = new Apartment(3, "Mieszkanie 3", "Piętro");
        Apartment apartment4 = new Apartment(4, "Mieszkanie 4", "Poddasze");

        // 2. Tworzymy pokoje
        Room room1 = new Room(1, "Pokój 1", 4);
        Room room2 = new Room(2, "Duży", 4);
        Room room3 = new Room(3, "Mały", 2);
        Room room4 = new Room(4, "Większy", 4);
        Room room5 = new Room(5, "Mniejszy", 3);
        Room room6 = new Room(6, "Skośny", 4);

        // 3. Przypisujemy pokoje do mieszkań
        apartment1.addRoom(room1);

        apartment2.addRoom(room2);
        apartment2.addRoom(room3);

        apartment3.addRoom(room4);
        apartment3.addRoom(room5);

        apartment4.addRoom(room6);

        // 4. Tworzymy ApartmentService
        ApartmentService apartmentService = new ApartmentService();

        apartmentService.addApartment(apartment1);
        apartmentService.addApartment(apartment2);
        apartmentService.addApartment(apartment3);
        apartmentService.addApartment(apartment4);

        // 5. Tworzymy ReservationService
        ReservationService reservationService = new ReservationService();

        try {

            // 6. Tworzymy rezerwacje
            Reservation reservation1 = new Reservation(
                    1,
                    "Jan Kowalski",
                    LocalDate.of(2026, 12, 15),
                    LocalDate.of(2026, 12, 20),
                    room2
            );

            Reservation reservation2 = new Reservation(
                    2,
                    "Anna Nowak",
                    LocalDate.of(2026, 12, 20),
                    LocalDate.of(2026, 12, 25),
                    room2
            );

            Reservation reservation3 = new Reservation(
                    3,
                    "Piotr Wiśniewski",
                    LocalDate.of(2026, 12, 15),
                    LocalDate.of(2026, 12, 20),
                    room3
            );

            // 7. Dodajemy rezerwacje
            reservationService.addReservation(reservation1);
            reservationService.addReservation(reservation2);
            reservationService.addReservation(reservation3);

            Reservation foundReservation = reservationService.findReservationById(2);
            if (foundReservation != null) {
                System.out.println("Nazwa gościa: " + foundReservation.getGuestName());
            } else {
                System.out.println("Reservation not found");
            }

            boolean cancelled = reservationService.cancelReservation(2);
            if (cancelled) {
                System.out.println("Reservation cancelled successfully");
            } else {
                System.out.println("Reservation not found");
            }

            boolean availableAfterCancellation = reservationService.isRoomAvailable(
                    2,
                    LocalDate.of(2026, 12, 20),
                    LocalDate.of(2026, 12, 25)
            );
            if (availableAfterCancellation) {
                System.out.println("Room is available after cancellation");
            } else {
                System.out.println("Room is NOT available after cancellation");
            }


            // 8. Wyświetlamy rezerwacje
            List<Reservation> reservations =
                    reservationService.getAllReservations();

            for (Reservation reservation : reservations) {

                System.out.println("Gość: " + reservation.getGuestName());
                System.out.println("Pokój: " + reservation.getRoom().getName());
                System.out.println("Od: " + reservation.getStartDate());
                System.out.println("Do: " + reservation.getEndDate());
                System.out.println();
            }

            // 9. Sprawdzamy dostępność pokoju Mały
            boolean available = reservationService.isRoomAvailable(
                    3,
                    LocalDate.of(2026, 12, 20),
                    LocalDate.of(2026, 12, 25)
            );

            if (available) {
                System.out.println("Room is available");
            } else {
                System.out.println("Room is NOT available");
            }

            // 10. Sprawdzamy dostępność całego mieszkania nr 2
            boolean apartmentAvailable = reservationService.isApartmentAvailable(
                    apartment2,
                    LocalDate.of(2026, 12, 25),
                    LocalDate.of(2026, 12, 30)
            );

            if (apartmentAvailable) {
                System.out.println("Apartment is available");
            } else {
                System.out.println("Apartment is NOT available");
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        // 11. Wyświetlamy liczbę rezerwacji
        System.out.println(
                "Total Reservations: " +
                        reservationService.getAllReservations().size()
        );

        // 12. Wyświetlamy mieszkania i pokoje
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

        // 13. Podsumowanie
        int totalBeds = apartmentService.calculateTotalBeds();
        System.out.println("Total Beds: " + totalBeds);

        int totalRooms = apartmentService.calculateTotalRooms();
        System.out.println("Total Rooms: " + totalRooms);
    }
}