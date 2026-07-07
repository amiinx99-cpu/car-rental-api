package com.carrental.system.controller;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.RentalDTO;
import com.carrental.system.service.RentalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllRentals() {
        return respond(rentalService.getAllRentals(0), true);
    }

    @GetMapping("/{rentalId}")
    public ResponseEntity<ApiResponse<?>> getRental(@PathVariable int rentalId) {
        return respond(rentalService.getAllRentals(rentalId), true);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addRental(@RequestBody RentalDTO rental) {
        return respond(rentalService.addRental(rental), false);
    }

    @PutMapping("/return/{rentalId}/{vehicleId}")
    public ResponseEntity<ApiResponse<?>> returnVehicle(@PathVariable int rentalId, @PathVariable int vehicleId) {
        return respond(rentalService.returnVehicle(rentalId, vehicleId), false);
    }

    @DeleteMapping("/{rentalId}")
    public ResponseEntity<ApiResponse<?>> deleteRental(@PathVariable int rentalId) {
        return respond(rentalService.deleteRental(rentalId), false);
    }

    private ResponseEntity<ApiResponse<?>> respond(ApiResponse<?> result, boolean notFoundOnFail) {
        if (result.isStatus()) {
            return ResponseEntity.ok(result);
        }
        return notFoundOnFail ? ResponseEntity.status(404).body(result) : ResponseEntity.badRequest().body(result);
    }
}
