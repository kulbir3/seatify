package com.seatify.service;

import com.seatify.entity.Category;
import com.seatify.repository.CategoryRepo;
import com.seatify.repository.EventRepo;
import org.atteo.evo.inflector.English;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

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

        String normalizedName = normalizeCategoryName(name);

        validateCategory(normalizedName, null);

        Category category = new Category();
        category.setName(normalizedName);
        category.setDescription(description);

        categoryRepo.save(category);
    }

    public void updateCategory(
            Long id, String name, String description) {

        Category category = getCategoryById(id);

        String normalizedName = normalizeCategoryName(name);

        validateCategory(normalizedName, id);

        category.setName(normalizedName);
        category.setDescription(description);

        categoryRepo.save(category);
    }

    private String normalizeCategoryName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name is required.");
        }

        String trimmedName = name.trim();

        String pluralName = English.plural(trimmedName);

        return pluralName.toUpperCase(Locale.ROOT);
    }

    private void validateCategory(String name, Long currentId) {

        if (name.length() > 50) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 50 characters.");
        }

        // Check normalized names, including categories
        // that may have been saved before this change.
        categoryRepo.findAll().stream()
                .filter(existing ->
                        currentId == null ||
                                !existing.getId().equals(currentId))
                .filter(existing ->
                        normalizeCategoryName(existing.getName())
                                .equals(name))
                .findFirst()
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Category already exists.");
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