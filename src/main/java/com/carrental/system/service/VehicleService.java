package com.carrental.system.service;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.VehicleDTO;
import com.carrental.system.model.Vehicle;
import com.carrental.system.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public ApiResponse<?> getAllVehicles(Integer vehicleId) {
        try {
            if (vehicleId != null && vehicleId != 0) {
                return vehicleRepository.findById(vehicleId)
                        .map(v -> ApiResponse.success("Vehicle data found", (Object) toDto(v)))
                        .orElseGet(() -> ApiResponse.failure("Vehicle not found"));
            }
            List<VehicleDTO> data = vehicleRepository.findAllByOrderByVehicleIdDesc()
                    .stream().map(this::toDto).collect(Collectors.toList());
            if (data.isEmpty()) {
                return ApiResponse.failure("Vehicle not found");
            }
            return ApiResponse.success("Vehicle data found", data);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> addVehicle(VehicleDTO dto) {
        try {
            Vehicle v = new Vehicle();
            v.setMake(dto.getMake());
            v.setModel(dto.getModel());
            v.setYear(dto.getYear());
            v.setLicensePlate(dto.getLicensePlate());
            v.setCategory(dto.getCategory());
            v.setDailyRate(dto.getDailyRate());
            v.setStatus(dto.getStatus());
            v.setMileage(dto.getMileage());
            vehicleRepository.save(v);
            return ApiResponse.success("Vehicle added successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> updateVehicle(VehicleDTO dto) {
        try {
            return vehicleRepository.findById(dto.getVehicleId()).map(v -> {
                v.setMake(dto.getMake());
                v.setModel(dto.getModel());
                v.setYear(dto.getYear());
                v.setLicensePlate(dto.getLicensePlate());
                v.setCategory(dto.getCategory());
                v.setDailyRate(dto.getDailyRate());
                v.setStatus(dto.getStatus());
                v.setMileage(dto.getMileage());
                vehicleRepository.save(v);
                return ApiResponse.success("Vehicle updated successfully");
            }).orElseGet(() -> ApiResponse.failure("Vehicle update failed"));
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> deleteVehicle(int vehicleId) {
        try {
            if (!vehicleRepository.existsById(vehicleId)) {
                return ApiResponse.failure("Vehicle deletion failed");
            }
            vehicleRepository.deleteById(vehicleId);
            return ApiResponse.success("Vehicle deleted successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    private VehicleDTO toDto(Vehicle v) {
        return new VehicleDTO(
                v.getVehicleId(), v.getMake(), v.getModel(), v.getYear(),
                v.getLicensePlate(), v.getCategory(), v.getDailyRate(),
                v.getStatus(), v.getMileage(), v.getCreatedAt()
        );
    }
}
