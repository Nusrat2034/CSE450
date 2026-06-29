package com.paperflow.submission.events.producers;

import com.paperflow.common.messaging.PaperSubmittedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaperSubmittedProducer {

    private static final Logger log = LoggerFactory.getLogger(PaperSubmittedProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public PaperSubmittedProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendPaperSubmittedEvent(UUID paperId, String title, UUID authorId, UUID conferenceId) {
        PaperSubmittedEvent event = new PaperSubmittedEvent(paperId, title, authorId, conferenceId);
        rabbitTemplate.convertAndSend("submission.exchange", "paper.submitted", event);
        log.info("[submission] Published PaperSubmittedEvent paperId={} title={}", paperId, title);
    }
}
