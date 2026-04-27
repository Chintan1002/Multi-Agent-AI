package com.nexus.repository;

import com.nexus.entity.FormResponse;
import com.nexus.entity.GoogleForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormResponseRepository extends JpaRepository<FormResponse, Long> {

    List<FormResponse> findByFormOrderByCreatedAtDesc(GoogleForm form);

    List<FormResponse> findByFormAndAiResponseSentFalse(GoogleForm form);

    long countByFormAndAiClassification(GoogleForm form, FormResponse.AiClassification classification);
}
