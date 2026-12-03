package com.employee.employee_management_system.controller;

import com.employee.employee_management_system.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            Model model) {

        if (username.isBlank() || password.isBlank()) {
            model.addAttribute("error", "Username and password are required.");
            return "register";
        }

        if (password.length() < 8) {
            model.addAttribute("error", "Password must contain at least 8 characters.");
            return "register";
        }

        boolean registered = userService.registerUser(username.trim(), password);

        if (registered) {
            return "redirect:/login?registered";
        }

        model.addAttribute("error", "Username already exists. Please choose another.");
        return "register";
    }
}