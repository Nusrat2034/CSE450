package com.paperflow.submission.events.producers;

import com.paperflow.common.messaging.ConferenceDeleteRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ConferenceDeleteRequestedProducer {

    private static final Logger log = LoggerFactory.getLogger(ConferenceDeleteRequestedProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public ConferenceDeleteRequestedProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void requestConferenceDeletion(UUID conferenceId, UUID requestedBy) {
        ConferenceDeleteRequestedEvent event = new ConferenceDeleteRequestedEvent(conferenceId, requestedBy);
        rabbitTemplate.convertAndSend("conference.exchange", "conference.delete.requested", event);
        log.info("[submission] Requested conference deletion conferenceId={}", conferenceId);
    }
}
