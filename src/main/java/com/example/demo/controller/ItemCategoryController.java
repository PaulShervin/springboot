package com.example.demo.controller;

import com.example.demo.entity.ItemCategory;
import com.example.demo.service.ItemCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class ItemCategoryController {
    private final ItemCategoryService itemCategoryService;

    public ItemCategoryController(ItemCategoryService itemCategoryService) {
        this.itemCategoryService = itemCategoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemCategory create(@Valid @RequestBody ItemCategory category) {
        return itemCategoryService.create(category);
    }

    @GetMapping
    public List<ItemCategory> findAll() {
        return itemCategoryService.findAll();
    }

    @GetMapping("/{id}")
    public ItemCategory findById(@PathVariable Long id) {
        return itemCategoryService.findById(id);
    }

    @PutMapping("/{id}")
    public ItemCategory update(@PathVariable Long id, @Valid @RequestBody ItemCategory category) {
        return itemCategoryService.update(id, category);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        itemCategoryService.delete(id);
    }
}
