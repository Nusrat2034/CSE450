package com.paperflow.cms.messaging;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class UserReplicaReconciler {

    @PersistenceContext
    private EntityManager em;

    @Transactional(propagation = Propagation.REQUIRED)
    public void rekeyUser(UUID staleId, UUID canonicalId, String email, String fullName) {
        if (staleId.equals(canonicalId)) {
            updateScalars(canonicalId, email, fullName);
            return;
        }
        repoint("conferences", "chair_id", canonicalId, staleId);
        repoint("conference_invitations", "user_id", canonicalId, staleId);
        repoint("user_roles", "user_id", canonicalId, staleId);
        em.createNativeQuery(
                "UPDATE users_local SET id = :n, email = :e, full_name = :f WHERE id = :s")
            .setParameter("n", canonicalId)
            .setParameter("e", email)
            .setParameter("f", fullName)
            .setParameter("s", staleId)
            .executeUpdate();
    }

    private void updateScalars(UUID id, String email, String fullName) {
        em.createNativeQuery(
                "UPDATE users_local SET email = :e, full_name = :f WHERE id = :id")
            .setParameter("e", email)
            .setParameter("f", fullName)
            .setParameter("id", id)
            .executeUpdate();
    }

    private void repoint(String table, String column, UUID canonicalId, UUID staleId) {
        em.createNativeQuery(
                "UPDATE " + table + " SET " + column + " = :n WHERE " + column + " = :s")
            .setParameter("n", canonicalId)
            .setParameter("s", staleId)
            .executeUpdate();
    }
}
