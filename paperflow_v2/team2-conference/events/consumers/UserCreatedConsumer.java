package com.paperflow.conference.events.consumers;

import com.paperflow.common.messaging.UserCreatedEvent;
import com.paperflow.cms.service.ConferenceService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class UserCreatedConsumer {

    private final ConferenceService conferenceService;

    public UserCreatedConsumer(ConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @RabbitListener(queues = "conference.user.sync")
    public void handleUserCreatedEvent(UserCreatedEvent event) {
        System.out.println("Processing UserCreatedEvent for: " + event.getEmail());
    }
}
