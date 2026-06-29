package com.paperflow.identity.events.consumers;

import com.paperflow.cms.service.AuthService;
import com.paperflow.common.messaging.UserDeleteRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserDeleteRequestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserDeleteRequestedConsumer.class);

    private final AuthService authService;

    public UserDeleteRequestedConsumer(AuthService authService) {
        this.authService = authService;
    }

    @RabbitListener(queues = "identity.user.delete.requests")
    public void onUserDeleteRequested(UserDeleteRequestedEvent event) {
        log.info("[identity] UserDeleteRequestedEvent userId={} requestedBy={}",
                 event.getUserId(), event.getRequestedBy());
        try {
            authService.deleteUser(event.getUserId());
        } catch (Exception e) {
            log.warn("[identity] Failed to delete user {}: {}", event.getUserId(), e.getMessage());
        }
    }
}
