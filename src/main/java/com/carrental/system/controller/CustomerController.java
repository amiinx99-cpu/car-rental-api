package com.carrental.system.controller;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.CustomerDTO;
import com.carrental.system.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllCustomers() {
        ApiResponse<?> result = customerService.getAllCustomers(0);
        return respond(result, true);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<?>> getCustomer(@PathVariable int customerId) {
        ApiResponse<?> result = customerService.getAllCustomers(customerId);
        return respond(result, true);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addCustomer(@RequestBody CustomerDTO customer) {
        ApiResponse<?> result = customerService.addCustomer(customer);
        return respond(result, false);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<ApiResponse<?>> updateCustomer(@PathVariable int customerId, @RequestBody CustomerDTO customer) {
        customer.setCustomerId(customerId);
        ApiResponse<?> result = customerService.updateCustomer(customer);
        return respond(result, false);
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse<?>> deleteCustomer(@PathVariable int customerId) {
        ApiResponse<?> result = customerService.deleteCustomer(customerId);
        return respond(result, false);
    }

    private ResponseEntity<ApiResponse<?>> respond(ApiResponse<?> result, boolean notFoundOnFail) {
        if (result.isStatus()) {
            return ResponseEntity.ok(result);
        }
        return notFoundOnFail ? ResponseEntity.status(404).body(result) : ResponseEntity.badRequest().body(result);
    }
}
