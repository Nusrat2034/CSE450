package com.paperflow.identity.events.producers;

import com.paperflow.cms.domain.User;
import com.paperflow.cms.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * On boot, republishes UserCreatedEvent for every existing user in the identity DB.
 * Downstream services apply these as idempotent upserts into their users_local table,
 * so replicas catch up without manual seeding.
 */
@Component
public class UserReplayRunner implements ApplicationListener<ApplicationReadyEvent> {

    private final UserRepository userRepository;
    private final UserCreatedProducer userCreatedProducer;

    public UserReplayRunner(UserRepository userRepository,
                            UserCreatedProducer userCreatedProducer) {
        this.userRepository = userRepository;
        this.userCreatedProducer = userCreatedProducer;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        List<User> users = userRepository.findAll();
        System.out.println("[identity] Replaying " + users.size() + " UserCreatedEvent(s) on startup");
        for (User u : users) {
            userCreatedProducer.sendUserCreatedEvent(
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getAffiliation()
            );
        }
    }
}
