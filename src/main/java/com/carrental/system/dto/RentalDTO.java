package com.carrental.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalDTO {
    private Integer rentalId;
    private Integer customerId;
    private Integer vehicleId;
    private Integer userId;
    private LocalDate startDate;
    private LocalDate expectedEndDate;
    private LocalDate actualEndDate;
    private BigDecimal dailyRate;
    private Integer totalDays;
    private BigDecimal totalAmount;
    private String status;
    private String notes;
    private LocalDateTime createdAt;

    // Computed/read-only fields (equivalent to the SQL JOIN columns in Rentalhelper.cs)
    private String customerName;
    private String vehicleName;
}
