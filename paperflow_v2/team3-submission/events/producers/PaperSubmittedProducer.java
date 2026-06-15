package com.paperflow.submission.events.producers;

import com.paperflow.common.messaging.PaperSubmittedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaperSubmittedProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendPaperSubmittedEvent(String paperId, String title, String authorId, String conferenceId) {
        PaperSubmittedEvent event = new PaperSubmittedEvent(paperId, title, authorId, conferenceId);
        
        // Publish to the 'submission.exchange' with the 'paper.submitted' routing key
        rabbitTemplate.convertAndSend("submission.exchange", "paper.submitted", event);
        
        System.out.println("Published PaperSubmittedEvent: " + title);
    }
}
