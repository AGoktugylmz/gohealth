package com.cosmosboard.gohealth.entity;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.NaturalId;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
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
@Table(name = "roles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"name"}, name = "uk_roles_unique_name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
        joinColumns = @JoinColumn(
            name = "role_id",
            foreignKey = @ForeignKey(name = "fk_user_roles_role_id"),
            nullable = false
        ),
        inverseJoinColumns = @JoinColumn(
            name = "user_id",
            foreignKey = @ForeignKey(name = "fk_user_roles_user_id"),
            nullable = false
        ),
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"user_id", "role_id"}, name = "uk_user_roles_unique_user_id_role_id")
        }
    )
    @Builder.Default
    private List<User> users = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "name", length = 10)
    @NaturalId
    private AppConstants.RoleEnum name;

    public Role(AppConstants.RoleEnum name) {
        this.name = name;
    }
}
