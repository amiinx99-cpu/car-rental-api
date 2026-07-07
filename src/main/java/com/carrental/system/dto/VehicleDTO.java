package com.carrental.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {
    private Integer vehicleId;
    private String make;
    private String model;
    private Integer year;
    private String licensePlate;
    private String category;
    private BigDecimal dailyRate;
    private String status;
    private Integer mileage;
    private LocalDateTime createdAt;
}
