package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.OfferConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OfferConversationRepository extends JpaRepository<OfferConversation, String>, JpaSpecificationExecutor<OfferConversation> {

}