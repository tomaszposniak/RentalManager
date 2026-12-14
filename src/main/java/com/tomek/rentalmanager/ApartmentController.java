package com.tomek.rentalmanager;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;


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
}