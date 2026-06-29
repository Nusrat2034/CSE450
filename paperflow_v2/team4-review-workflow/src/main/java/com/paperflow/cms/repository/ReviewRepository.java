package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    List<Review> findByAssignment_Paper_Id(UUID paperId);
}
