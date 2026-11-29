package com.seatify.controller;

import com.seatify.entity.User;
import com.seatify.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String manageUsers(Model model) {

        model.addAttribute(
                "users",
                userService.getAllUsers()
        );

        return "admin/users";
    }

    @PostMapping("/{id}/role")
    public String updateRole(
            @PathVariable Long id,
            @RequestParam User.Role role,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            userService.updateUserRole(
                    id,
                    role,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "User role updated successfully."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/users";
    }
}