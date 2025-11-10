package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.EmployeeRepository;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    private final UserService userService;

    private final MessageSourceService messageSourceService;

    /**
     * Returns the Employee object associated with the given User object and the given isOwner value.
     * @param user The User object to find the associated Employee object.
     * @param isOwner The boolean value indicating whether to find the Employee object with owner role or not.
     * @return The Employee object associated with the given User object and the given isOwner value.
     * @throws NotFoundException if no Employee object is found with the given User object and the given isOwner value.
     */
    public Employee findByUserAndIsOwner(User user, Boolean isOwner) {
        return existByUserAndIsOwner(user, isOwner)
                .orElseThrow(() -> new NotFoundException(messageSourceService.get("user_not_found")));
    }

    /**
     * Returns an Optional object containing the Employee object associated with the given User object and the given isOwner value.
     * @param user The User object to check for associated Employee object.
     * @param isOwner The boolean value indicating whether to check for Employee object with owner role or not.
     * @return An Optional object containing the Employee object associated with the given User object and the given isOwner value.
     */
    public Optional<Employee> existByUserAndIsOwner(User user, Boolean isOwner) {
        return employeeRepository.findByUserAndIsOwner(user, isOwner);
    }

    /**
     * Find and retrieve an Employee by their unique identifier (ID).
     *
     * @param employeeId String
     * @return Employee
     */
    public Employee findByOneId(String employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException(messageSourceService.get("employee_not_found")));
    }

    /**
     * Find and retrieve a list of Employees associated with a specific User and having a given ownership status.
     *
     * @param user     User
     * @param isOwner  Boolean
     * @return A list of Employee
     */
    public List<Employee> findAllByUserAndIsOwner(User user, Boolean isOwner) {
        return employeeRepository.findAllByUserAndIsOwner(user, isOwner);
    }

    /**
     * Retrieve a list of Employees associated with a specific User.
     *
     * @param user User
     * @return A list of Employee
     */
    public List<Employee> findAllByUser(User user) {
        return employeeRepository.findAllByUser(user);
    }

    /**
     * Returns a Page object containing all the Employee objects associated with the given Company object,
     * based on the provided pagination criteria.
     * @param company The Company object to retrieve the Employee objects for.
     * @param paginationCriteria The pagination criteria to be applied for the page.
     * @return A Page object containing all the Employee objects associated with the given Company object.
     */
    public Page<Employee> findAllByCompany(Company company, PaginationCriteria paginationCriteria) {
        return employeeRepository.findAllByCompany(company, PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Creates a new Employee object with the given Company and isOwner objects.
     * @param company The Company object to associate the new Employee object with.
     * @param isOwner The boolean value indicating whether the new Employee object should have owner role or not.
     * @return The newly created Employee object.
     */
    public Employee createEmployee(Company company, Boolean isOwner) {
        return createEmployee(company, isOwner, userService.getUser());
    }

    /**
     * Creates a new Employee object with the given Company, isOwner, and User objects.
     * @param company The Company object to associate the new Employee object with.
     * @param isOwner The boolean value indicating whether the new Employee object should have owner role or not.
     * @param user The User object to associate the new Employee object with.
     * @return The newly created Employee object.
     */
    public Employee createEmployee(Company company, Boolean isOwner, User user) {
        Employee employee = new Employee();
        employee.setOwner(isOwner);
        employee.setCompany(company);
        employee.setUser(user);
        return save(employee);
    }

    /**
     * Saves the given Employee object to the employee repository.
     * @param employee Employee.
     * @return Employee
     */
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * Deletes the given Employee object from the employee repository.
     * @param employee Employee.
     */
    public void delete(Employee employee) {
        employeeRepository.delete(employee);
    }
}