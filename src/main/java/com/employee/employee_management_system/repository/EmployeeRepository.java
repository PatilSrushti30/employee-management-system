package com.employee.employee_management_system.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.employee.employee_management_system.Employee;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("SELECT e FROM Employee e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Employee> searchEmployees(@Param("keyword") String keyword);
    
    @Query("SELECT e FROM Employee e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Employee> searchEmployees(
            @Param("keyword") String keyword,
            Pageable pageable);
    

    
    @Query("SELECT COUNT(e) FROM Employee e")
    long countEmployees();
    
    @Query("SELECT e.department, COUNT(e) FROM Employee e GROUP BY e.department ORDER BY e.department")
    List<Object[]> countEmployeesByDepartment();


    @Query("SELECT COUNT(DISTINCT e.department) FROM Employee e")
    long countDepartments();
    Page<Employee> findAll(Pageable pageable);

    // Check whether an email already exists
    boolean existsByEmailIgnoreCase(String email);
    // Find employee using email
    Optional<Employee> findByEmailIgnoreCase(String email);
  
    Page<Employee> findByDepartmentIgnoreCase(
            String department,
            Pageable pageable);
 
    @Query("SELECT e FROM Employee e WHERE " +
    	       "(:keyword IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
    	       "OR LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
    	       "AND (:department IS NULL OR LOWER(e.department) = LOWER(:department))")
    	Page<Employee> searchEmployeesByKeywordAndDepartment(
    	        @Param("keyword") String keyword,
    	        @Param("department") String department,
    	        Pageable pageable);
}
/*He kay karel?

JpaRepository mule aaplyala employee records sathi he operations miltat:

Add Employee
View Employees
Update Employee
Delete Employee

Ya operations sathi aaplyala swatah SQL queries lihinyachi garaj nahi.*/