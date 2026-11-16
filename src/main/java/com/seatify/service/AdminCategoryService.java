package com.seatify.service;

import com.seatify.entity.Category;
import com.seatify.repository.CategoryRepo;
import com.seatify.repository.EventRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminCategoryService {

    private final CategoryRepo categoryRepo;
    private final EventRepo eventRepo;

    public AdminCategoryService(
            CategoryRepo categoryRepo,
            EventRepo eventRepo) {
        this.categoryRepo = categoryRepo;
        this.eventRepo = eventRepo;
    }

    public List<Category> getAllCategories() {
        return categoryRepo.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found."));
    }

    public void addCategory(String name, String description) {
        validateCategory(name, null);

        Category category = new Category();
        category.setName(name.trim());
        category.setDescription(description);

        categoryRepo.save(category);
    }

    public void updateCategory(
            Long id, String name, String description) {

        Category category = getCategoryById(id);

        validateCategory(name, id);

        category.setName(name.trim());
        category.setDescription(description);

        categoryRepo.save(category);
    }

    private void validateCategory(String name, Long currentId) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name is required.");
        }

        if (name.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 50 characters.");
        }

        categoryRepo.findByNameIgnoreCase(name.trim())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(currentId)) {
                        throw new IllegalArgumentException(
                                "Category already exists.");
                    }
                });
    }

    @Transactional
    public void deleteCategory(Long id) {

        Category category = getCategoryById(id);

        if (eventRepo.existsByCategory_Id(id)) {
            throw new IllegalStateException(
                    "Cannot delete a category that is used by existing events.");
        }

        categoryRepo.delete(category);
    }
}