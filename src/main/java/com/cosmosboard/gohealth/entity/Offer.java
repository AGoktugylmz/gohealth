package com.cosmosboard.gohealth.entity;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.Type;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.ManyToOne;
import javax.persistence.JoinColumn;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.Column;
import javax.persistence.Enumerated;
import javax.persistence.EnumType;
import javax.persistence.CascadeType;
import javax.persistence.OneToMany;
import javax.persistence.ElementCollection;
import javax.persistence.CollectionTable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "offers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Offer extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(
        name = "demand_id",
        referencedColumnName = "id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_offer_demand_demand_id")
    )
    private Demand demand;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(
        name = "company_id",
        referencedColumnName = "id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_offer_company_company_id")
    )
    private Company company;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    @Type(type = "org.hibernate.type.BigDecimalType")
    private BigDecimal price;

    @Column(name = "transaction_at")
    private LocalDateTime transactionAt;

    @Column(name = "cancel_at")
    private LocalDateTime cancelAt;

    @Column(name = "cancel_message")
    private String cancelMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 12, nullable = false)
    @Builder.Default
    private AppConstants.OfferStatusEnum status = AppConstants.OfferStatusEnum.WAITING;

    @OneToMany(mappedBy = "offer", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OfferConversation> conversations = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(
            name = "updated_by_id",
            referencedColumnName = "id",
            foreignKey = @ForeignKey(name = "fk_offer_user_updated_by_id")
    )
    private User updatedBy;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(
            name = "employee_id",
            referencedColumnName = "id",
            nullable = true,
            foreignKey = @ForeignKey(name = "fk_offer_employee_employee_id")
    )
    private Employee employee;

    @ElementCollection
    @CollectionTable(
            name = "offer_updates",
            joinColumns = @JoinColumn(name = "offer_id"),
            foreignKey = @ForeignKey(name = "fk_offer_updates")
    )
    @Column(name = "updates", nullable = false)
    private List<String> updates = new ArrayList<>();
}