package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.util.AppConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, String>, JpaSpecificationExecutor<Offer> {
    Optional<Offer> findOneByIdAndCompanyId(String id, String companyId);

    List<Offer> findAllByDemandIdAndCompanyId(String demandId, String companyId);

    long countByCompanyAndStatus(Company company, AppConstants.OfferStatusEnum status);

    List<Offer> findByCompanyAndStatus(Company company, AppConstants.OfferStatusEnum status);
}
