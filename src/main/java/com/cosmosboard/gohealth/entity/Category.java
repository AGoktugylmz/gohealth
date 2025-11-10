package com.cosmosboard.gohealth.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"name"}, name = "uk_categories_unique_name"),
    @UniqueConstraint(columnNames = {"slug"}, name = "uk_categories_unique_slug")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category extends BaseEntity {
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private String slug;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "content", columnDefinition = "text")
    private String content;

    @Column(name = "sort", nullable = false)
    private Long sort;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "location_categories",
            joinColumns = @JoinColumn(
                    name = "category_id",
                    foreignKey = @ForeignKey(name = "fk_categories_location_category_id"),
                    nullable = false
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "location_id",
                    foreignKey = @ForeignKey(name = "fk_categories_location_location_id"),
                    nullable = false
            ),
            uniqueConstraints = {
                @UniqueConstraint(columnNames = {"location_id", "category_id"}, name = "uk_location_categories_unique_location_id_category_id")
            }
    )
    @Builder.Default
    private List<Location> locations = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "company_categories",
        joinColumns = @JoinColumn(
            name = "category_id",
            foreignKey = @ForeignKey(name = "fk_category_company_category_id"),
            nullable = false
        ),
        inverseJoinColumns = @JoinColumn(
            name = "company_id",
            foreignKey = @ForeignKey(name = "fk_category_company_company_id"),
            nullable = false
        ),
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"company_id", "category_id"}, name = "uk_company_categories_unique_company_id_category_id")
        }
    )
    @Builder.Default
    private List<Company> companies = new ArrayList<>();
}
