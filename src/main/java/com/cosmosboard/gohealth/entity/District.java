package com.cosmosboard.gohealth.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(name = "districts", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"city_id", "name"}, name = "uk_districts_unique_name"),
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class District extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(
        name = "city_id",
        referencedColumnName = "id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_district_city_city_id")
    )
    private City city;

    @Column(name = "name", nullable = false, length = 50)
    private String name;
}
