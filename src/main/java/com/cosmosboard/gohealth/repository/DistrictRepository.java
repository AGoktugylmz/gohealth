package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DistrictRepository extends JpaRepository<District, String>, JpaSpecificationExecutor<District> {
    List<District> findAllByCityId(String cityId);

    boolean existsByCityIdAndName(String cityId, String name);

    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM District d WHERE " +
        "(d.city.id = :cityId AND d.name = :name) AND d.id <> :id")
    boolean existsByCityIdAndNameAndIdNot(@Param("cityId") String cityId, @Param("name") String name,
                                          @Param("id") String id);

    Optional<District> findByIdAndCityId(String id, String cityId);
}
