package com.paperflow.cms.messaging;

import com.paperflow.cms.domain.User;
import com.paperflow.cms.repository.UserRepository;
import com.paperflow.common.messaging.UserCreatedEvent;
import com.paperflow.common.messaging.UserDeletedEvent;
import com.paperflow.common.messaging.UserUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Real RabbitMQ consumer for identity user lifecycle events.
 * The queue `conference.user.sync` is bound to `identity.exchange`
 * with routing-key pattern `user.*`. Spring dispatches each delivery
 * to the correct @RabbitHandler based on the deserialized payload type
 * (via the __TypeId__ message header from Jackson2JsonMessageConverter).
 */
@Component
@RabbitListener(queues = "conference.user.sync")
public class UserEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);

    private final UserRepository userRepository;
    private final UserReplicaReconciler reconciler;

    public UserEventConsumer(UserRepository userRepository, UserReplicaReconciler reconciler) {
        this.userRepository = userRepository;
        this.reconciler = reconciler;
    }

    @RabbitHandler
    @Transactional
    public void onUserCreated(UserCreatedEvent event) {
        log.info("[conference] UserCreatedEvent userId={} email={}", event.getUserId(), event.getEmail());
        upsert(event.getUserId(), event.getEmail(), event.getFullName());
    }

    @RabbitHandler
    @Transactional
    public void onUserUpdated(UserUpdatedEvent event) {
        log.info("[conference] UserUpdatedEvent userId={} email={}", event.getUserId(), event.getEmail());
        upsert(event.getUserId(), event.getEmail(), event.getFullName());
    }

    @RabbitHandler
    @Transactional
    public void onUserDeleted(UserDeletedEvent event) {
        log.info("[conference] UserDeletedEvent userId={}", event.getUserId());
        userRepository.findById(event.getUserId()).ifPresent(userRepository::delete);
    }

    private void upsert(UUID id, String email, String fullName) {
        User existing = userRepository.findById(id).orElse(null);
        if (existing != null) {
            if (email != null) existing.setEmail(email);
            if (fullName != null) existing.setFullName(fullName);
            userRepository.save(existing);
            return;
        }
        if (email != null) {
            Optional<User> byEmail = userRepository.findByEmail(email);
            if (byEmail.isPresent() && !id.equals(byEmail.get().getId())) {
                reconciler.rekeyUser(byEmail.get().getId(), id, email, fullName);
                return;
            }
        }
        User fresh = new User();
        fresh.setId(id);
        if (email != null) fresh.setEmail(email);
        if (fullName != null) fresh.setFullName(fullName);
        userRepository.save(fresh);
    }
}
