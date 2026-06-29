package com.paperflow.cms.repository;

import com.paperflow.cms.domain.CheckLocal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CheckLocalRepository extends JpaRepository<CheckLocal, UUID> {

    Optional<CheckLocal> findByPaperId(UUID paperId);
}
