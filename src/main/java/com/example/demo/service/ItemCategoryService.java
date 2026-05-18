package com.example.demo.service;

import com.example.demo.entity.ItemCategory;
import com.example.demo.repository.ItemCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemCategoryService {
    private final ItemCategoryRepository itemCategoryRepository;

    public ItemCategoryService(ItemCategoryRepository itemCategoryRepository) {
        this.itemCategoryRepository = itemCategoryRepository;
    }

    public ItemCategory create(ItemCategory category) {
        return itemCategoryRepository.save(category);
    }

    public List<ItemCategory> findAll() {
        return itemCategoryRepository.findAll();
    }

    public ItemCategory findById(Long id) {
        return itemCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    public ItemCategory update(Long id, ItemCategory updatedCategory) {
        ItemCategory category = findById(id);
        category.setName(updatedCategory.getName());
        category.setDescription(updatedCategory.getDescription());
        return itemCategoryRepository.save(category);
    }

    public void delete(Long id) {
        itemCategoryRepository.delete(findById(id));
    }
}
