package com.paperflow.identity.events.producers;

import com.paperflow.common.messaging.UserCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserCreatedProducer {

    private final RabbitTemplate rabbitTemplate;

    public UserCreatedProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendUserCreatedEvent(UUID userId, String email, String fullName, String affiliation) {
        UserCreatedEvent event = new UserCreatedEvent(userId, email, fullName, affiliation);
        rabbitTemplate.convertAndSend("identity.exchange", "user.created", event);
        System.out.println("[identity] Published UserCreatedEvent for: " + email);
    }
}
