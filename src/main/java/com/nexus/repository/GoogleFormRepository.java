package com.nexus.repository;

import com.nexus.entity.GoogleForm;
import com.nexus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GoogleFormRepository extends JpaRepository<GoogleForm, Long> {

    List<GoogleForm> findByUserOrderByCreatedAtDesc(User user);

    Optional<GoogleForm> findByFormId(String formId);

    List<GoogleForm> findByUserAndStatus(User user, GoogleForm.FormStatus status);

    long countByUser(User user);
}
