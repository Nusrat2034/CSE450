package com.paperflow.submission.events.producers;

import com.paperflow.common.messaging.PaperDeletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaperLifecycleProducer {

    private static final Logger log = LoggerFactory.getLogger(PaperLifecycleProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public PaperLifecycleProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishPaperDeleted(UUID paperId, UUID conferenceId) {
        PaperDeletedEvent event = new PaperDeletedEvent(paperId, conferenceId);
        rabbitTemplate.convertAndSend("submission.exchange", "paper.deleted", event);
        log.info("[submission] Published PaperDeletedEvent paperId={}", paperId);
    }
}
