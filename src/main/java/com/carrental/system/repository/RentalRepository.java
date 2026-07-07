package com.carrental.system.repository;

import com.carrental.system.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Integer> {
    List<Rental> findAllByOrderByRentalIdDesc();
}
