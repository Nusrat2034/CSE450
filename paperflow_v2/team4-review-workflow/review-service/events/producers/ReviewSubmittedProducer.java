package com.paperflow.review.events.producers;

import com.paperflow.common.messaging.ReviewSubmittedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReviewSubmittedProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendReviewSubmittedEvent(String reviewId, String paperId, String reviewerId, int score) {
        ReviewSubmittedEvent event = new ReviewSubmittedEvent(reviewId, paperId, reviewerId, score);
        
        // Publish to the 'review.exchange' with the 'review.submitted' routing key
        rabbitTemplate.convertAndSend("review.exchange", "review.submitted", event);
        
        System.out.println("Published ReviewSubmittedEvent: " + reviewId);
    }
}
