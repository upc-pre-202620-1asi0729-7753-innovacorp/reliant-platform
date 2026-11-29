package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.repositories;

import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.entities.NewsletterSubscriptionPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NewsletterSubscriptionPersistenceRepository extends JpaRepository<NewsletterSubscriptionPersistenceEntity, Long> {

    @Query("select s from NewsletterSubscriptionPersistenceEntity s where s.email = :email")
    Optional<NewsletterSubscriptionPersistenceEntity> findByEmail(@Param("email") String email);
}
