package com.cosmosboard.gohealth.entity;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Company extends BaseEntity {
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    @JoinColumn(
        name = "city_id",
        referencedColumnName = "id",
        foreignKey = @ForeignKey(name = "fk_company_city_city_id")
    )
    private City city;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    @JoinColumn(
        name = "district_id",
        referencedColumnName = "id",
        foreignKey = @ForeignKey(name = "fk_company_district_district_id")
    )
    private District district;

    @Column(name = "address", columnDefinition = "text", nullable = false)
    private String address;

    @Column(name = "tax_office", nullable = false, length = 50)
    private String taxOffice;

    @Column(name = "tax_number", nullable = false, length = 25)
    private String taxNumber;

    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Location> locations = new ArrayList<>();

    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Employee> employees = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "company_categories",
        joinColumns = @JoinColumn(
            name = "company_id",
            foreignKey = @ForeignKey(name = "fk_company_category_company_id"),
            nullable = false
        ),
        inverseJoinColumns = @JoinColumn(
            name = "category_id",
            foreignKey = @ForeignKey(name = "fk_company_category_category_id"),
            nullable = false
        ),
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"company_id", "category_id"}, name = "uk_company_categories_unique_company_id_category_id")
        }
    )
    @Builder.Default
    private List<Category> categories = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 12, nullable = false)
    @Builder.Default
    private AppConstants.CompanyStatusEnum status = AppConstants.CompanyStatusEnum.WAITING;
}