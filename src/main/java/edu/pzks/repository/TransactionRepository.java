package edu.pzks.repository;

import edu.pzks.models.Transaction;
import jakarta.persistence.EntityManager;

import java.util.List;

public class TransactionRepository extends BaseRepository<Transaction, Long> {

    public TransactionRepository(EntityManager em) {
        super(em, Transaction.class);
    }

    public List<Transaction> findPending() {
        return em.createQuery(
                "SELECT t FROM Transaction t WHERE t.taApproved = false", Transaction.class)
                .getResultList();
    }
}
