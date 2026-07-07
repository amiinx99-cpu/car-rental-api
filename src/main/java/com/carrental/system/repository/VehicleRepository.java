package com.carrental.system.repository;

import com.carrental.system.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {
    List<Vehicle> findAllByOrderByVehicleIdDesc();
}
