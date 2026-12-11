package com.tomek.rentalmanager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private List<Reservation> reservations = new ArrayList<>();

    public void addReservation(Reservation reservation) {
        boolean available = isRoomAvailable(
                reservation.getRoom().getId(),
                reservation.getStartDate(),
                reservation.getEndDate()
        );
        if (!available) {
            throw new IllegalArgumentException("Room is already booked for these dates");
        }
        reservations.add(reservation);
    }



    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

    public boolean hasReservationForRoom(int roomId) {
            for (Reservation reservation : reservations) {
                if (reservation.getRoom().getId() == roomId) {
                    return true;
                }
            }
            return false;
        }

    public boolean isRoomAvailable(int roomId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Reservation dates cannot be null");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid reservation dates");
        }
        for (Reservation reservation : reservations) {
            if (reservation.getRoom().getId() == roomId) {
                LocalDate existingStart = reservation.getStartDate();
                LocalDate existingEnd = reservation.getEndDate();
                if (startDate.isBefore(existingEnd) && endDate.isAfter(existingStart)) {
                        return false;
                }
            }
        }
        return true;
    }

    public boolean isApartmentAvailable(Apartment apartment, LocalDate startDate, LocalDate endDate) {
        for (Room room : apartment.getRooms()) {
            if (!isRoomAvailable(room.getId(), startDate, endDate)) {
                    return  false;
            }
        }
        return true;
    }

    public Reservation findReservationById(int id) {
        for (Reservation reservation : reservations) {
            if (reservation.getId() == id) {
                return reservation;
            }
        }
            return null;
    }

    public boolean cancelReservation(int id) {
        Reservation reservation = findReservationById(id);
        if (reservation != null) {
            return reservations.remove(reservation);
        }
        return false;
    }

   }
