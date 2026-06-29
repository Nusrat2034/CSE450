package com.paperflow.submission.events.consumers;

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
            em.createNativeQuery(
                    "UPDATE users_local SET email = :e, full_name = :f WHERE id = :id")
                .setParameter("e", email)
                .setParameter("f", fullName)
                .setParameter("id", canonicalId)
                .executeUpdate();
            return;
        }
        repoint("papers", "created_by", canonicalId, staleId);
        repoint("paper_authors", "user_id", canonicalId, staleId);
        em.createNativeQuery(
                "UPDATE users_local SET id = :n, email = :e, full_name = :f WHERE id = :s")
            .setParameter("n", canonicalId)
            .setParameter("e", email)
            .setParameter("f", fullName)
            .setParameter("s", staleId)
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
