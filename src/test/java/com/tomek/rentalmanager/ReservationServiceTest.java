package com.tomek.rentalmanager;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReservationServiceTest {
    @Test
    void shouldAddReservation() {
        ReservationService reservationService = new ReservationService();
        Room room = new Room(1, "Test Room", 2);
        Reservation reservation = new Reservation(1, "Test Guest",
                LocalDate.of(2026,12,15),
                LocalDate.of(2026, 12, 20),
                room);
        reservationService.addReservation(reservation);
        List<Reservation> reservations = reservationService.getAllReservations();
        assertEquals(1, reservations.size());
    }

    @Test
    void shouldRejectOverlappingReservation() {
        ReservationService reservationService = new ReservationService();
        Room room = new Room(1, "Test Room", 2);
        Reservation reservation1 = new Reservation(1, "Jan Kowalski",
                LocalDate.of(2026,12,15),
                LocalDate.of(2026,12,20), room);
        Reservation reservation2 = new Reservation(2, "Anna Nowak",
                LocalDate.of(2026,12,18),
                LocalDate.of(2026,12,22), room);

        reservationService.addReservation(reservation1);
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.addReservation(reservation2);
        });
        assertEquals(1, reservationService.getAllReservations().size());
    }

    @Test
    void shouldCancelReservation() {
        ReservationService reservationService = new ReservationService();
        Room room = new Room(1, "Test Room", 2);
        Reservation reservation1 = new Reservation(1, "Jan Kowalski",
                LocalDate.of(2026,12,15),
                LocalDate.of(2026,12,20), room);

        reservationService.addReservation(reservation1);
        boolean cancelled = reservationService.cancelReservation(1);
        assertEquals(0, reservationService.getAllReservations().size());
        assertEquals(true, cancelled);
    }

    @Test
    void shouldReturnFalseWhenCancellingNonExistingReservation() {
        ReservationService reservationService = new ReservationService();
        boolean cancelled = reservationService.cancelReservation(99);
        assertEquals(false, cancelled);
    }
}
