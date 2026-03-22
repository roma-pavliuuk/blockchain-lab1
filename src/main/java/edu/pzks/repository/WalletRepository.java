package edu.pzks.repository;

import edu.pzks.models.Wallet;
import jakarta.persistence.EntityManager;


public class WalletRepository extends BaseRepository<Wallet, String> {

    public WalletRepository(EntityManager em) {
        super(em, Wallet.class);
    }
}
