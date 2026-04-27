package com.nexus.repository;

import com.nexus.entity.AgentLog;
import com.nexus.entity.AgentLog.AgentType;
import com.nexus.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentLogRepository extends JpaRepository<AgentLog, Long> {

    Page<AgentLog> findByUser(User user, Pageable pageable);

    List<AgentLog> findByUserAndAgentTypeOrderByCreatedAtDesc(User user, AgentType agentType);

    long countByUser(User user);

    long countByUserAndStatus(User user, AgentLog.Status status);
}
