package com.example.demo.controller;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.UserRole;
import com.example.demo.service.CampusUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class CampusUserController {
    private final CampusUserService campusUserService;

    public CampusUserController(CampusUserService campusUserService) {
        this.campusUserService = campusUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampusUser create(@Valid @RequestBody CampusUser user) {
        return campusUserService.create(user);
    }

    @GetMapping
    public List<CampusUser> findAll(@RequestParam(required = false) UserRole role) {
        return campusUserService.findAll(role);
    }

    @GetMapping("/{id}")
    public CampusUser findById(@PathVariable Long id) {
        return campusUserService.findById(id);
    }

    @PutMapping("/{id}")
    public CampusUser update(@PathVariable Long id, @Valid @RequestBody CampusUser user) {
        return campusUserService.update(id, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        campusUserService.delete(id);
    }
}
