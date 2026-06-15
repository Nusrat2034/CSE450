package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, String> {

    List<Review> findByAssignment_Paper_Id(String paperId);
}

