package com.paperflow.submission.events.consumers;

import com.paperflow.common.messaging.*;
import org.springframework.stereotype.Service;

@Service
public class IdentityEventConsumer {

    // @RabbitListener(queues = "#{submissionQueue}")
    public void handleIdentityEvent(Object event) {
        if (event instanceof UserUpdatedEvent) {
            System.out.println("Submission Service: Updating author name for " + ((UserUpdatedEvent) event).getUserId());
        }
    }
}
