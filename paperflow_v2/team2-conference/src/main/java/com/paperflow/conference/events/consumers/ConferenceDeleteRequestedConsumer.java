package com.paperflow.conference.events.consumers;

import com.paperflow.cms.service.ConferenceService;
import com.paperflow.common.messaging.ConferenceDeleteRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ConferenceDeleteRequestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(ConferenceDeleteRequestedConsumer.class);

    private final ConferenceService conferenceService;

    public ConferenceDeleteRequestedConsumer(ConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @RabbitListener(queues = "conference.conference.delete.requests")
    public void onConferenceDeleteRequested(ConferenceDeleteRequestedEvent event) {
        log.info("[conference] ConferenceDeleteRequestedEvent conferenceId={} requestedBy={}",
                 event.getConferenceId(), event.getRequestedBy());
        try {
            conferenceService.deleteConference(event.getConferenceId());
        } catch (Exception e) {
            log.warn("[conference] Failed to delete conference {}: {}", event.getConferenceId(), e.getMessage());
        }
    }
}
