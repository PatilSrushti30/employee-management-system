package com.employee.employee_management_system.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Sort;

import java.util.List;


import com.employee.employee_management_system.Employee;
import com.employee.employee_management_system.repository.EmployeeRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import java.util.Comparator;

@Controller
public class EmployeeController {


private final EmployeeRepository employeeRepository;

public EmployeeController(EmployeeRepository employeeRepository) {
    this.employeeRepository = employeeRepository;
}


@GetMapping("/employees")
public String listEmployees(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String department,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "name") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDir,
        Model model) {

    int pageSize = 5;

    if (page < 0) {
        page = 0;
    }

    if (!sortBy.equals("name")
            && !sortBy.equals("email")
            && !sortBy.equals("department")
            && !sortBy.equals("salary")) {
        sortBy = "name";
    }

    if (!sortDir.equalsIgnoreCase("asc")
            && !sortDir.equalsIgnoreCase("desc")) {
        sortDir = "asc";
    }

    Sort.Direction direction =
            sortDir.equalsIgnoreCase("desc")
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;

    PageRequest pageRequest = PageRequest.of(
            page,
            pageSize,
            Sort.by(direction, sortBy)
    );

    String searchKeyword =
            (keyword == null || keyword.trim().isEmpty())
                    ? null : keyword.trim();

    String selectedDepartment =
            (department == null || department.trim().isEmpty())
                    ? null : department.trim();

    Page<Employee> employeePage;

    if (searchKeyword != null || selectedDepartment != null) {

        employeePage = employeeRepository
                .searchEmployeesByKeywordAndDepartment(
                        searchKeyword,
                        selectedDepartment,
                        pageRequest
                );

    } else {
        employeePage = employeeRepository.findAll(pageRequest);
    }

    model.addAttribute("employees", employeePage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", employeePage.getTotalPages());
    model.addAttribute("keyword", keyword);
    model.addAttribute("department", department);
    model.addAttribute("sortBy", sortBy);
    model.addAttribute("sortDir", sortDir);

    model.addAttribute(
            "departments",
            employeeRepository.findAll().stream()
                    .map(Employee::getDepartment)
                    .filter(d -> d != null && !d.trim().isEmpty())
                    .distinct()
                    .sorted()
                    .toList()
    );

    return "employees";
}

@GetMapping("/employees/export/pdf")
public void exportEmployeesPdf(
jakarta.servlet.http.HttpServletResponse response)
throws java.io.IOException {


response.setContentType("application/pdf");
response.setHeader(
        "Content-Disposition",
        "attachment; filename=employees.pdf");

List<Employee> employees = employeeRepository.findAll();

try {
    com.lowagie.text.Document document =
            new com.lowagie.text.Document();

    com.lowagie.text.pdf.PdfWriter.getInstance(
            document, response.getOutputStream());

    document.open();

    document.add(new com.lowagie.text.Paragraph(
            "Employee Management System"));

    document.add(new com.lowagie.text.Paragraph(" "));

    com.lowagie.text.pdf.PdfPTable table =
            new com.lowagie.text.pdf.PdfPTable(5);

    table.addCell("ID");
    table.addCell("Name");
    table.addCell("Email");
    table.addCell("Department");
    table.addCell("Salary");

    for (Employee employee : employees) {
        table.addCell(String.valueOf(employee.getId()));
        table.addCell(employee.getName());
        table.addCell(employee.getEmail());
        table.addCell(employee.getDepartment());
        table.addCell(String.valueOf(employee.getSalary()));
    }

    document.add(table);
    document.close();

} catch (com.lowagie.text.DocumentException e) {
    throw new java.io.IOException(
            "Error generating employee PDF", e);
}


}


@GetMapping("/employees/add")
public String showAddForm(Model model) {
    model.addAttribute("employee", new Employee());
    return "add-employee";
}

@PostMapping("/employees/save")
public String saveEmployee(
@Valid Employee employee,
BindingResult result,
Model model) {


if (employeeRepository.existsByEmailIgnoreCase(
        employee.getEmail().trim())) {

    result.rejectValue(
            "email",
            "duplicate",
            "This email is already registered. Please use another email.");
}

if (result.hasErrors()) {
    model.addAttribute("employee", employee);
    return "add-employee";
}

employee.setEmail(employee.getEmail().trim());
employeeRepository.save(employee);

return "redirect:/employees?success=added";


}


@GetMapping("/employees/edit/{id}")
public String showEditForm(@PathVariable Long id, Model model) {
    Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Invalid employee ID: " + id));

    model.addAttribute("employee", employee);
    return "edit-employee";
}

@PostMapping("/employees/update/{id}")
public String updateEmployee(
        @PathVariable Long id,
        @Valid Employee employee,
        BindingResult result,
        Model model) {

	String email = employee.getEmail() == null
	        ? ""
	        : employee.getEmail().trim();

    if (employeeRepository.existsByEmailIgnoreCase(email)) {

        Employee existingEmployee = employeeRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid employee ID: " + id));

        if (!existingEmployee.getEmail().equalsIgnoreCase(email)) {
            result.rejectValue(
                    "email",
                    "duplicate",
                    "This email is already registered. Please use another email.");
        }
    }

    if (result.hasErrors()) {
        employee.setId(id);
        model.addAttribute("employee", employee);
        return "edit-employee";
    }

    employee.setId(id);
    employee.setEmail(email);
    employeeRepository.save(employee);

    return "redirect:/employees?success=updated";
}


@PostMapping("/employees/delete/{id}")
public String deleteEmployee(@PathVariable Long id) {
    employeeRepository.deleteById(id);
    return "redirect:/employees?success=deleted";
}

@GetMapping("/dashboard")
public String dashboard(
Model model,
org.springframework.security.core.Authentication authentication) {


model.addAttribute("username", authentication.getName());

model.addAttribute(
        "totalEmployees",
        employeeRepository.countEmployees()
);

model.addAttribute(
        "totalDepartments",
        employeeRepository.countDepartments()
);

model.addAttribute(
        "averageSalary",
        employeeRepository.findAll()
                .stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0.0)
);

model.addAttribute(
        "departmentCounts",
        employeeRepository.countEmployeesByDepartment()
);

return "dashboard";


}


}

/* Ha controller kay karel?
/employees — Employee list dakhavel.
/employees/add — Add Employee form open karel.
/employees/save — Form madhil employee information database madhye save karel.

Note: He URLs work karanyasathi aaplyala don HTML files create karavya lagtil: employees.html ani add-employee.html.
Ha code kay karto?
showEditForm() — Employee chi existing information form madhye dakhavto.
updateEmployee() — Changes database madhye save karto.
deleteEmployee() — Employee record delete karto.
*
*/