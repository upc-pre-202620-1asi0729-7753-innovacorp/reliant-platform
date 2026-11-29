package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.entities;

import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.NewsletterSubscriptionStatus;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "newsletter_subscriptions", uniqueConstraints = @UniqueConstraint(name = "uk_newsletter_email", columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor
public class NewsletterSubscriptionPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "email", nullable = false, length = 160)
    private String email;

    @Column(name = "source", nullable = false, length = 60)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private NewsletterSubscriptionStatus status;

    @Column(name = "provider_member_id", length = 80)
    private String providerMemberId;

    @Column(name = "failure_reason", length = 300)
    private String failureReason;
}
