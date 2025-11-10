package com.cosmosboard.gohealth.entity;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(
        name = "user_id",
        referencedColumnName = "id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_notification_user_user_id")
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 12, nullable = false)
    @Builder.Default
    private AppConstants.NotificationTypeEnum type = AppConstants.NotificationTypeEnum.GENERAL;

    @Column(name = "content_id")
    private String contentId;

    @Column(name = "url")
    private String url;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 12, nullable = false)
    @Builder.Default
    private AppConstants.NotificationStatusEnum status = AppConstants.NotificationStatusEnum.UNREAD;
}
