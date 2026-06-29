package com.paperflow.identity.events.producers;

import com.paperflow.common.messaging.UserDeletedEvent;
import com.paperflow.common.messaging.UserUpdatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserLifecycleProducer {

    private final RabbitTemplate rabbitTemplate;

    public UserLifecycleProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserUpdated(UUID userId, String email, String fullName, String affiliation) {
        UserUpdatedEvent event = new UserUpdatedEvent(userId, email, fullName, affiliation);
        rabbitTemplate.convertAndSend("identity.exchange", "user.updated", event);
        System.out.println("[identity] Published UserUpdatedEvent for: " + userId);
    }

    public void publishUserDeleted(UUID userId) {
        UserDeletedEvent event = new UserDeletedEvent(userId);
        rabbitTemplate.convertAndSend("identity.exchange", "user.deleted", event);
        System.out.println("[identity] Published UserDeletedEvent for: " + userId);
    }
}
