package com.carrental.system.controller;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.VehicleDTO;
import com.carrental.system.service.VehicleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllVehicles() {
        return respond(vehicleService.getAllVehicles(0), true);
    }

    @GetMapping("/{vehicleId}")
    public ResponseEntity<ApiResponse<?>> getVehicle(@PathVariable int vehicleId) {
        return respond(vehicleService.getAllVehicles(vehicleId), true);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addVehicle(@RequestBody VehicleDTO vehicle) {
        return respond(vehicleService.addVehicle(vehicle), false);
    }

    @PutMapping("/{vehicleId}")
    public ResponseEntity<ApiResponse<?>> updateVehicle(@PathVariable int vehicleId, @RequestBody VehicleDTO vehicle) {
        vehicle.setVehicleId(vehicleId);
        return respond(vehicleService.updateVehicle(vehicle), false);
    }

    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<ApiResponse<?>> deleteVehicle(@PathVariable int vehicleId) {
        return respond(vehicleService.deleteVehicle(vehicleId), false);
    }

    private ResponseEntity<ApiResponse<?>> respond(ApiResponse<?> result, boolean notFoundOnFail) {
        if (result.isStatus()) {
            return ResponseEntity.ok(result);
        }
        return notFoundOnFail ? ResponseEntity.status(404).body(result) : ResponseEntity.badRequest().body(result);
    }
}
