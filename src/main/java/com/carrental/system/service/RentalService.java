package com.carrental.system.service;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.RentalDTO;
import com.carrental.system.model.Customer;
import com.carrental.system.model.Payment;
import com.carrental.system.model.Rental;
import com.carrental.system.model.Vehicle;
import com.carrental.system.repository.CustomerRepository;
import com.carrental.system.repository.PaymentRepository;
import com.carrental.system.repository.RentalRepository;
import com.carrental.system.repository.UserRepository;
import com.carrental.system.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public RentalService(RentalRepository rentalRepository,
                          CustomerRepository customerRepository,
                          VehicleRepository vehicleRepository,
                          UserRepository userRepository,
                          PaymentRepository paymentRepository) {
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    public ApiResponse<?> getAllRentals(Integer rentalId) {
        try {
            if (rentalId != null && rentalId != 0) {
                return rentalRepository.findById(rentalId)
                        .map(r -> ApiResponse.success("Rental data found", (Object) toDto(r)))
                        .orElseGet(() -> ApiResponse.failure("Rental not found"));
            }
            List<RentalDTO> data = rentalRepository.findAllByOrderByRentalIdDesc()
                    .stream().map(this::toDto).collect(Collectors.toList());
            if (data.isEmpty()) {
                return ApiResponse.failure("Rental not found");
            }
            return ApiResponse.success("Rental data found", data);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    @Transactional
    public ApiResponse<?> addRental(RentalDTO dto) {
        try {
            Customer customer = customerRepository.findById(dto.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                    .orElseThrow(() -> new RuntimeException("Vehicle not found"));
            var user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            int totalDays = (int) ChronoUnit.DAYS.between(dto.getStartDate(), dto.getExpectedEndDate());
            BigDecimal totalAmount = dto.getDailyRate().multiply(BigDecimal.valueOf(totalDays));

            Rental rental = new Rental();
            rental.setCustomer(customer);
            rental.setVehicle(vehicle);
            rental.setUser(user);
            rental.setStartDate(dto.getStartDate());
            rental.setExpectedEndDate(dto.getExpectedEndDate());
            rental.setDailyRate(dto.getDailyRate());
            rental.setTotalDays(totalDays);
            rental.setTotalAmount(totalAmount);
            rental.setStatus("Active");
            rental.setNotes(dto.getNotes());
            rentalRepository.save(rental);

            vehicle.setStatus("Rented");
            vehicleRepository.save(vehicle);

            return ApiResponse.success("Rental created successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    @Transactional
    public ApiResponse<?> returnVehicle(int rentalId, int vehicleId) {
        try {
            Rental rental = rentalRepository.findById(rentalId).orElse(null);
            if (rental == null) {
                return ApiResponse.failure("Rental not found");
            }

            long daysBetween = ChronoUnit.DAYS.between(rental.getStartDate(), LocalDate.now());
            int actualDays = daysBetween == 0 ? 1 : (int) daysBetween;
            BigDecimal actualAmount = rental.getDailyRate().multiply(BigDecimal.valueOf(actualDays));

            rental.setStatus("Returned");
            rental.setActualEndDate(LocalDate.now());
            rental.setTotalDays(actualDays);
            rental.setTotalAmount(actualAmount);
            rentalRepository.save(rental);

            Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
            if (vehicle != null) {
                vehicle.setStatus("Available");
                vehicleRepository.save(vehicle);
            }

            return ApiResponse.success("Vehicle returned successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    @Transactional
    public ApiResponse<?> deleteRental(int rentalId) {
        try {
            List<Payment> payments = paymentRepository.findByRental_RentalId(rentalId);
            paymentRepository.deleteAll(payments);

            if (!rentalRepository.existsById(rentalId)) {
                return ApiResponse.failure("Rental deletion failed");
            }
            rentalRepository.deleteById(rentalId);
            return ApiResponse.success("Rental deleted successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    private RentalDTO toDto(Rental r) {
        RentalDTO dto = new RentalDTO();
        dto.setRentalId(r.getRentalId());
        dto.setCustomerId(r.getCustomer().getCustomerId());
        dto.setVehicleId(r.getVehicle().getVehicleId());
        dto.setUserId(r.getUser().getUserId());
        dto.setStartDate(r.getStartDate());
        dto.setExpectedEndDate(r.getExpectedEndDate());
        dto.setActualEndDate(r.getActualEndDate());
        dto.setDailyRate(r.getDailyRate());
        dto.setTotalDays(r.getTotalDays());
        dto.setTotalAmount(r.getTotalAmount());
        dto.setStatus(r.getStatus());
        dto.setNotes(r.getNotes());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setCustomerName(r.getCustomer().getFullName());
        dto.setVehicleName(r.getVehicle().getMake() + " " + r.getVehicle().getModel()
                + " (" + r.getVehicle().getYear() + ")");
        return dto;
    }
}
