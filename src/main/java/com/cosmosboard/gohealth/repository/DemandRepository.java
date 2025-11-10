package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.util.AppConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DemandRepository extends JpaRepository<Demand, String>, JpaSpecificationExecutor<Demand> {
    Optional<Demand> findOneByIdAndUserId(String id, String userId);

    @Query("SELECT e FROM Demand e WHERE e.endDate BETWEEN ?1 AND ?2 and e.status = ?3")
    List<Demand> findWithEndDateWithin6Hours(LocalDateTime now, LocalDateTime sixHoursFromNow, AppConstants.DemandStatusEnum status);
}
