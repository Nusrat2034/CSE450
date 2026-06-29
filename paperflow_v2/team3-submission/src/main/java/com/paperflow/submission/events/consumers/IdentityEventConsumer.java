package com.paperflow.submission.events.consumers;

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
 * Real RabbitMQ consumer for identity user lifecycle events on
 * `submission.user.sync`, bound to `identity.exchange` with pattern `user.*`.
 * Spring dispatches to the @RabbitHandler matching the payload type
 * (via __TypeId__ from Jackson2JsonMessageConverter).
 */
@Component
@RabbitListener(queues = "submission.user.sync")
public class IdentityEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(IdentityEventConsumer.class);

    private final UserRepository userRepository;
    private final UserReplicaReconciler reconciler;

    public IdentityEventConsumer(UserRepository userRepository, UserReplicaReconciler reconciler) {
        this.userRepository = userRepository;
        this.reconciler = reconciler;
    }

    @RabbitHandler
    @Transactional
    public void onUserCreated(UserCreatedEvent event) {
        log.info("[submission] UserCreatedEvent userId={} email={}", event.getUserId(), event.getEmail());
        upsert(event.getUserId(), event.getEmail(), event.getFullName());
    }

    @RabbitHandler
    @Transactional
    public void onUserUpdated(UserUpdatedEvent event) {
        log.info("[submission] UserUpdatedEvent userId={} email={}", event.getUserId(), event.getEmail());
        upsert(event.getUserId(), event.getEmail(), event.getFullName());
    }

    @RabbitHandler
    @Transactional
    public void onUserDeleted(UserDeletedEvent event) {
        log.info("[submission] UserDeletedEvent userId={}", event.getUserId());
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
