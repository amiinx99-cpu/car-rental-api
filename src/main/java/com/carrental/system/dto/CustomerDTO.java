package com.carrental.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    private Integer customerId;
    private String fullName;
    private String email;
    private String phone;
    private String nationalId;
    private String address;
    private String licenseNumber;
    private Boolean isBlacklisted;
    private LocalDateTime createdAt;
}
