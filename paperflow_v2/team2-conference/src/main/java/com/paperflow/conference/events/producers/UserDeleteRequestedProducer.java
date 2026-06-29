package com.paperflow.conference.events.producers;

import com.paperflow.common.messaging.UserDeleteRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserDeleteRequestedProducer {

    private static final Logger log = LoggerFactory.getLogger(UserDeleteRequestedProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public UserDeleteRequestedProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void requestUserDeletion(UUID userId, UUID requestedBy) {
        UserDeleteRequestedEvent event = new UserDeleteRequestedEvent(userId, requestedBy);
        rabbitTemplate.convertAndSend("identity.exchange", "user.delete.requested", event);
        log.info("[conference] Requested user deletion userId={}", userId);
    }
}
