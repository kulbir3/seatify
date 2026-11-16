package com.seatify.controller;

import com.seatify.service.AdminCategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final AdminCategoryService categoryService;

    public AdminCategoryController(
            AdminCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String showCategories(Model model) {
        model.addAttribute(
                "categories", categoryService.getAllCategories());
        return "admin/categories";
    }

    @GetMapping("/add")
    public String showAddForm() {
        return "admin/add-category";
    }

    @PostMapping("/add")
    public String addCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.addCategory(name, description);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Category added successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
            return "redirect:/admin/categories/add";
        }

        return "redirect:/admin/categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id, Model model) {

        model.addAttribute(
                "category", categoryService.getCategoryById(id));

        return "admin/edit-category";
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.updateCategory(id, name, description);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Category updated successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
            return "redirect:/admin/categories/edit/" + id;
        }

        return "redirect:/admin/categories";
    }

    @PostMapping("/delete/{id}")
    public String deleteCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.deleteCategory(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Category deleted successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/categories";
    }
}