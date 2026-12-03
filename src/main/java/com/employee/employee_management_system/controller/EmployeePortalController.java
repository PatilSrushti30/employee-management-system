package com.employee.employee_management_system.controller;

import com.employee.employee_management_system.Employee;
import com.employee.employee_management_system.repository.EmployeeRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EmployeePortalController {

    private final EmployeeRepository employeeRepository;

    public EmployeePortalController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(
            Authentication authentication,
            Model model) {

        String username = authentication.getName();

        Employee employee = employeeRepository
                .findByEmailIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee record not found"));

        model.addAttribute("employee", employee);
        model.addAttribute("username", username);

        return "employee-dashboard";
    }
}