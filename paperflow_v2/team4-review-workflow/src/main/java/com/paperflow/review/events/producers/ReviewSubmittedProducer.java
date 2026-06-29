package com.paperflow.review.events.producers;

import com.paperflow.common.messaging.ReviewSubmittedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ReviewSubmittedProducer {

    private static final Logger log = LoggerFactory.getLogger(ReviewSubmittedProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public ReviewSubmittedProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendReviewSubmittedEvent(UUID reviewId, UUID paperId, UUID reviewerId, int score) {
        ReviewSubmittedEvent event = new ReviewSubmittedEvent(reviewId, paperId, reviewerId, score);
        rabbitTemplate.convertAndSend("review.exchange", "review.submitted", event);
        log.info("[review] Published ReviewSubmittedEvent reviewId={}", reviewId);
    }
}
