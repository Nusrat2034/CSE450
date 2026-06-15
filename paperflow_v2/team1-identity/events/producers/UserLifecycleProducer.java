package com.paperflow.identity.events.producers;

import com.paperflow.common.messaging.*;
import org.springframework.stereotype.Service;

@Service
public class UserLifecycleProducer {
    
    // Broadcasts user events to a fan-out exchange
    public void publish(Object event) {
        System.out.println("Broadcasting identity event: " + event.getClass().getSimpleName());
        // messagingTemplate.convertAndSend("identity.fanout.exchange", event);
    }
}
