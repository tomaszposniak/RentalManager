package com.tomek.rentalmanager;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RoomTest {

    @Test
    void shouldRejectRoomWithZeroBeds() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Room(10, "Pokój testowy", 0);
        });
    }
    @Test
    void shouldRejectRoomWithNegativeBeds() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Room(11, "Pokój testowy", -3);
        });
    }
    @Test
    void shouldCreateRoomWithOneBed() {
        Room room = new Room(12, "Pokój jednoosobowy", 1);

        assertEquals(1, room.getBedsCount());
    }
}