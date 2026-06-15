package com.paperflow.review.events.consumers;

import com.paperflow.common.messaging.*;
import org.springframework.stereotype.Service;

@Service
public class IdentityEventConsumer {

    // @RabbitListener(queues = "#{reviewQueue}")
    public void handleIdentityEvent(Object event) {
        if (event instanceof UserUpdatedEvent) {
            System.out.println("Review Service: Syncing user profile changes for " + ((UserUpdatedEvent) event).getUserId());
        }
    }
}
