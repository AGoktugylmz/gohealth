package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String>, JpaSpecificationExecutor<Employee> {
    Optional<Employee> findByUser(User user);

    Optional<Employee> findByUserAndIsOwner(User user, Boolean isOwner);

    List<Employee> findAllByUserAndIsOwner(User user, Boolean isOwner);

    Page<Employee> findAllByCompany(Company company, Pageable pageable);

    List<Employee> findAllByUser(User user);
}