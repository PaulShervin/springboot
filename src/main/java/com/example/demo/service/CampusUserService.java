package com.example.demo.service;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.UserRole;
import com.example.demo.repository.CampusUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CampusUserService {
    private final CampusUserRepository campusUserRepository;

    public CampusUserService(CampusUserRepository campusUserRepository) {
        this.campusUserRepository = campusUserRepository;
    }

    public CampusUser create(CampusUser user) {
        return campusUserRepository.save(user);
    }

    public List<CampusUser> findAll(UserRole role) {
        if (role == null) {
            return campusUserRepository.findAll();
        }
        return campusUserRepository.findByRole(role);
    }

    public CampusUser findById(Long id) {
        return campusUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    public CampusUser update(Long id, CampusUser updatedUser) {
        CampusUser user = findById(id);
        user.setFullName(updatedUser.getFullName());
        user.setEmail(updatedUser.getEmail());
        user.setCampusId(updatedUser.getCampusId());
        user.setPhoneNumber(updatedUser.getPhoneNumber());
        user.setRole(updatedUser.getRole());
        return campusUserRepository.save(user);
    }

    public void delete(Long id) {
        campusUserRepository.delete(findById(id));
    }
}
