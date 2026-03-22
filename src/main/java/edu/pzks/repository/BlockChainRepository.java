package edu.pzks.repository;

import edu.pzks.models.BlockChainRecord;
import jakarta.persistence.EntityManager;
import java.util.Optional;

public class BlockChainRepository extends BaseRepository<BlockChainRecord, Long> {

    public BlockChainRepository(EntityManager em) {
        super(em, BlockChainRecord.class);
    }

    public Optional<BlockChainRecord> findLast() {
        return em.createQuery(
                "SELECT b FROM BlockChainRecord b ORDER BY b.rowId DESC", BlockChainRecord.class)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }
}
