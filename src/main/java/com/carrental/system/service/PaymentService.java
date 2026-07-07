package com.carrental.system.service;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.PaymentDTO;
import com.carrental.system.model.Payment;
import com.carrental.system.model.Rental;
import com.carrental.system.model.Vehicle;
import com.carrental.system.repository.PaymentRepository;
import com.carrental.system.repository.RentalRepository;
import com.carrental.system.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public PaymentService(PaymentRepository paymentRepository,
                           RentalRepository rentalRepository,
                           VehicleRepository vehicleRepository) {
        this.paymentRepository = paymentRepository;
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public ApiResponse<?> getAllPayments(Integer paymentId) {
        try {
            if (paymentId != null && paymentId != 0) {
                return paymentRepository.findById(paymentId)
                        .map(p -> ApiResponse.success("Payment data found", (Object) toDto(p)))
                        .orElseGet(() -> ApiResponse.failure("Payment not found"));
            }
            List<PaymentDTO> data = paymentRepository.findAllByOrderByPaymentIdDesc()
                    .stream().map(this::toDto).collect(Collectors.toList());
            if (data.isEmpty()) {
                return ApiResponse.failure("Payment not found");
            }
            return ApiResponse.success("Payment data found", data);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    @Transactional
    public ApiResponse<?> addPayment(PaymentDTO dto) {
        try {
            Rental rental = rentalRepository.findById(dto.getRentalId())
                    .orElseThrow(() -> new RuntimeException("Rental not found"));

            Payment payment = new Payment();
            payment.setRental(rental);
            payment.setAmount(dto.getAmount());
            payment.setPaymentMethod(dto.getPaymentMethod());
            payment.setStatus(dto.getStatus());
            payment.setNotes(dto.getNotes());
            paymentRepository.save(payment);

            // Auto-return the rental and free the vehicle when payment is Completed
            // (equivalent behavior to Paymenthelper.cs AddPayment)
            if ("Completed".equals(dto.getStatus())) {
                long days = ChronoUnit.DAYS.between(rental.getStartDate(), LocalDate.now());
                rental.setStatus("Returned");
                rental.setActualEndDate(LocalDate.now());
                rental.setTotalDays((int) days);
                rental.setTotalAmount(dto.getAmount());
                rentalRepository.save(rental);

                Vehicle vehicle = rental.getVehicle();
                vehicle.setStatus("Available");
                vehicleRepository.save(vehicle);
            }

            return ApiResponse.success("Payment added successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> updatePaymentStatus(int paymentId, String status) {
        try {
            return paymentRepository.findById(paymentId).map(p -> {
                p.setStatus(status);
                paymentRepository.save(p);
                return ApiResponse.success("Payment status updated successfully");
            }).orElseGet(() -> ApiResponse.failure("Payment status update failed"));
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> deletePayment(int paymentId) {
        try {
            if (!paymentRepository.existsById(paymentId)) {
                return ApiResponse.failure("Payment deletion failed");
            }
            paymentRepository.deleteById(paymentId);
            return ApiResponse.success("Payment deleted successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> getTotalRevenue() {
        try {
            BigDecimal total = paymentRepository.getTotalRevenue();
            return ApiResponse.success("Total revenue calculated", total == null ? BigDecimal.ZERO : total);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    private PaymentDTO toDto(Payment p) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPaymentId(p.getPaymentId());
        dto.setRentalId(p.getRental().getRentalId());
        dto.setAmount(p.getAmount());
        dto.setPaymentDate(p.getPaymentDate());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setStatus(p.getStatus());
        dto.setNotes(p.getNotes());
        dto.setCustomerName(p.getRental().getCustomer().getFullName());
        Vehicle v = p.getRental().getVehicle();
        dto.setVehicleName(v.getMake() + " " + v.getModel() + " (" + v.getYear() + ")");
        return dto;
    }
}
