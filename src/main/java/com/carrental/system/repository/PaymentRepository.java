package com.carrental.system.repository;

import com.carrental.system.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    List<Payment> findAllByOrderByPaymentIdDesc();

    List<Payment> findByRental_RentalId(Integer rentalId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'Completed'")
    BigDecimal getTotalRevenue();
}
