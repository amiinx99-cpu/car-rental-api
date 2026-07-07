package com.carrental.system.repository;

import com.carrental.system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    List<User> findAllByOrderByUserIdDesc();
    Optional<User> findByEmail(String email);
}
