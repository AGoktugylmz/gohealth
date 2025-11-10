package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String>, JpaSpecificationExecutor<Category> {
    boolean existsByName(String name);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Category c WHERE " +
        "c.name = :name AND c.id <> :id")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") String id);

    long countBySlugStartingWith(String slug);

    long countBySlugStartingWithAndIdNot(String slug, String id);

    List<Category> findAllByOrderBySortAsc();

    List<Category> findAllByIsActiveOrderBySortAsc(boolean isActive);

    Category findFirstBySortLessThanOrderBySortDesc(Long sort);

    Category findFirstBySortGreaterThanOrderBySortAsc(Long sort);

    Optional<Category> findOneByIdOrSlugIgnoreCase(String id, String slug);

    Optional<Category> findByIdAndIsActive(String id, Boolean isActive);
}
