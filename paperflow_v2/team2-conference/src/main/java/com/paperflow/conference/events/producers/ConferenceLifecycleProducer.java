package com.paperflow.conference.events.producers;

import com.paperflow.common.messaging.ConferenceDeletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ConferenceLifecycleProducer {

    private static final Logger log = LoggerFactory.getLogger(ConferenceLifecycleProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public ConferenceLifecycleProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishConferenceDeleted(UUID conferenceId) {
        ConferenceDeletedEvent event = new ConferenceDeletedEvent(conferenceId);
        rabbitTemplate.convertAndSend("conference.exchange", "conference.deleted", event);
        log.info("[conference] Published ConferenceDeletedEvent conferenceId={}", conferenceId);
    }
}
