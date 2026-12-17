package com.tomek.rentalmanager;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;


@RestController
public class ApartmentController {

    private final ApartmentService apartmentService;

    public ApartmentController(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
    }

    @GetMapping("/api/apartments")
    public List<Apartment> getApartments() {
        return apartmentService.getAllApartments();
    }

    @GetMapping("/api/apartments/{id}")
    public ResponseEntity<Apartment> getApartmentById(@PathVariable("id") int id) {
        Apartment apartment = apartmentService.findApartmentById(id);
        if (apartment == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(apartment);
    }

    @PostMapping("/api/apartments")
    public ResponseEntity<Void> addApartment(@RequestBody Apartment apartment) {
        boolean added = apartmentService.addApartment(apartment);
        if (!added) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/api/apartments/{id}")
    public ResponseEntity<Void> updateApartment(
            @PathVariable("id") int id,
            @RequestBody UpdateApartmentRequest apartment) {
        boolean updated = apartmentService.updateApartment(id, apartment);
        if (!updated) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/apartments/{id}")
    public ResponseEntity<Void> deleteApartment(@PathVariable("id") int id) {
        boolean deleted = apartmentService.removeApartmentById(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/api/apartments/{apartmentId}/rooms/{roomId}/beds")
    public ResponseEntity<Void> updateRoomBeds(
            @PathVariable int apartmentId,
            @PathVariable int roomId,
            @RequestBody int bedsCount) {

        try {
            boolean updated = apartmentService.updateRoomBeds(
                    apartmentId, roomId, bedsCount);

            if (!updated) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }


}