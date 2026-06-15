package com.paperflow.submission.events.consumers;

import com.paperflow.common.messaging.UserCreatedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class UserCreatedConsumer {

    @RabbitListener(queues = "submission.user.sync")
    public void handleUserCreatedEvent(UserCreatedEvent event) {
        System.out.println("Processing UserCreatedEvent in Submission Service for: " + event.getEmail());
    }
}
