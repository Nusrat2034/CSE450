package com.paperflow.cms.repository;

import com.paperflow.cms.domain.ConferenceUserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConferenceUserRoleRepository extends JpaRepository<ConferenceUserRole, UUID> {

    Optional<ConferenceUserRole> findByToken(String token);

    List<ConferenceUserRole> findByConfId(UUID confId);

    boolean existsByUserIdAndConfId(UUID userId, UUID confId);
}
