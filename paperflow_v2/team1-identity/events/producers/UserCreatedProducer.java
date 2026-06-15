package com.paperflow.identity.events.producers;

import com.paperflow.common.messaging.UserCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserCreatedProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendUserCreatedEvent(String userId, String email, String fullName) {
        UserCreatedEvent event = new UserCreatedEvent(userId, email, fullName);
        
        // Publish to the 'identity.exchange' with the 'user.created' routing key
        rabbitTemplate.convertAndSend("identity.exchange", "user.created", event);
        
        System.out.println("Published UserCreatedEvent for: " + email);
    }
}
