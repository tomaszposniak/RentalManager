package com.tomek.rentalmanager;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;


@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@SpringBootTest
public class ApartmentServiceIntegrationTest {
    @Autowired
    private ApartmentService apartmentService;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbcTemplate;


    @Test
    void shouldUpdateRoomBedsAndSaveToDatabase() {
        Apartment apartment = apartmentService.findApartmentById(2);
        Room room = apartment.findRoomById(3);

        assertEquals(2, room.getBedsCount());

        boolean updated = apartmentService.updateRoomBeds(2, 3, 5);
        assertTrue(updated);
        entityManager.clear();

        Apartment reloadedApartment = apartmentService.findApartmentById(2);
        Room reloadedRoom = reloadedApartment.findRoomById(3);
        assertEquals(5, reloadedRoom.getBedsCount());
        Integer bedsCountFromDatabase = jdbcTemplate.queryForObject(
                "SELECT BEDS_COUNT FROM ROOM WHERE ID = ?",
                Integer.class,
                3
        );
        assertEquals(5, bedsCountFromDatabase);
            }
    @Test
    void shouldReturnFalseWhenRoomDoesNotExist() {
        boolean updated = apartmentService.updateRoomBeds(2, 9999, 5);

        assertFalse(updated);
    }

    @Test
    void shouldReturnFalseWhenApartmentDoesNotExist() {
        boolean updated = apartmentService.updateRoomBeds(9999, 3, 5);

        assertFalse(updated);
    }

    @Test
    void shouldThrowExceptionWhenBedsCountIsZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            apartmentService.updateRoomBeds(2, 3, 0);
        });
    }

}
