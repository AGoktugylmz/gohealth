package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, String>, JpaSpecificationExecutor<Company> {

    List<Company> findAllByCity(City city);
}
