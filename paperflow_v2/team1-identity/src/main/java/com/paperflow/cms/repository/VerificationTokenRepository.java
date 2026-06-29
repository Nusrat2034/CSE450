package com.paperflow.cms.repository;

import com.paperflow.cms.domain.TokenType;
import com.paperflow.cms.domain.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, UUID> {

    Optional<VerificationToken> findByToken(String token);

    List<VerificationToken> findByUser_IdAndType(UUID userId, TokenType type);
}
