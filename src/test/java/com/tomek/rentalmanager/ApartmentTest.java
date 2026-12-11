package com.tomek.rentalmanager;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApartmentTest {
    @Test
    void shouldCalculateTotalBeds() {
        Apartment apartment = new Apartment(1, "Test Apartment", "Parter");
        Room room1 = new Room(1, "Duży", 4);
        Room room2 = new Room(2, "Mały", 2);
        apartment.addRoom(room1);
        apartment.addRoom(room2);
        assertEquals(6, apartment.calculateBedsCount());
    }
    @Test
    void shouldReturnZeroBedsForEmptyApartment() {
        Apartment apartment = new Apartment(2, "Empty Apartment", "Parter");
        assertEquals(0, apartment.calculateBedsCount());
    }
}
