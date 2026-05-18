package com.example.demo.repository;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CampusUserRepository extends JpaRepository<CampusUser, Long> {
    Optional<CampusUser> findByEmail(String email);

    List<CampusUser> findByRole(UserRole role);
}
