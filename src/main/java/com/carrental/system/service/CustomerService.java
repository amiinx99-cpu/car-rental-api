package com.carrental.system.service;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.CustomerDTO;
import com.carrental.system.model.Customer;
import com.carrental.system.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public ApiResponse<?> getAllCustomers(Integer customerId) {
        try {
            if (customerId != null && customerId != 0) {
                return customerRepository.findById(customerId)
                        .map(c -> ApiResponse.success("Customer data found", (Object) toDto(c)))
                        .orElseGet(() -> ApiResponse.failure("Customer not found"));
            }
            List<CustomerDTO> data = customerRepository.findAllByOrderByCustomerIdDesc()
                    .stream().map(this::toDto).collect(Collectors.toList());
            if (data.isEmpty()) {
                return ApiResponse.failure("Customer not found");
            }
            return ApiResponse.success("Customer data found", data);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> addCustomer(CustomerDTO dto) {
        try {
            Customer c = new Customer();
            c.setFullName(dto.getFullName());
            c.setEmail(dto.getEmail());
            c.setPhone(dto.getPhone());
            c.setNationalId(dto.getNationalId());
            c.setAddress(dto.getAddress());
            c.setLicenseNumber(dto.getLicenseNumber());
            c.setIsBlacklisted(false);
            customerRepository.save(c);
            return ApiResponse.success("Customer added successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> updateCustomer(CustomerDTO dto) {
        try {
            return customerRepository.findById(dto.getCustomerId()).map(c -> {
                c.setFullName(dto.getFullName());
                c.setEmail(dto.getEmail());
                c.setPhone(dto.getPhone());
                c.setNationalId(dto.getNationalId());
                c.setAddress(dto.getAddress());
                c.setLicenseNumber(dto.getLicenseNumber());
                c.setIsBlacklisted(dto.getIsBlacklisted());
                customerRepository.save(c);
                return ApiResponse.success("Customer updated successfully");
            }).orElseGet(() -> ApiResponse.failure("Customer update failed"));
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> deleteCustomer(int customerId) {
        try {
            if (!customerRepository.existsById(customerId)) {
                return ApiResponse.failure("Customer deletion failed");
            }
            customerRepository.deleteById(customerId);
            return ApiResponse.success("Customer deleted successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    private CustomerDTO toDto(Customer c) {
        return new CustomerDTO(
                c.getCustomerId(), c.getFullName(), c.getEmail(), c.getPhone(),
                c.getNationalId(), c.getAddress(), c.getLicenseNumber(),
                c.getIsBlacklisted(), c.getCreatedAt()
        );
    }
}
