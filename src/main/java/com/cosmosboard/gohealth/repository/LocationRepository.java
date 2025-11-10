package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;

public interface LocationRepository extends JpaRepository<Location, String> {
    @Transactional
    @Modifying
    @Query("delete from Location l where l.id = ?1")
    void deleteById(String id);
}
