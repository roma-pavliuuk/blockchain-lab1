package edu.pzks.service;

import edu.pzks.models.*;
import edu.pzks.repository.BlockChainRepository;
import edu.pzks.util.CryptoUtil;
import edu.pzks.util.JpaUtil;
import jakarta.persistence.EntityManager;

public class TransactionService {


    public long makeTransaction(String fromId, String toId, double amount) {
        EntityManager em = JpaUtil.getEntityManager();
        try {

            Wallet senderWallet = em.find(Wallet.class, fromId);
            if (senderWallet == null || senderWallet.getBalance() < amount) {
                System.out.printf("[TX] ПОМИЛКА: недостатньо коштів! " +
                        "(баланс=%.2f, потрібно=%.2f)%n",
                        senderWallet == null ? 0 : senderWallet.getBalance(), amount);
                return -1;
            }

            BlockChainRecord prev = new BlockChainRepository(em).findLast().orElse(null);
            String prevHash  = prev != null ? prev.getBlockchainHash() : "0";
            String prevNonce = prev != null ? prev.getNonce()          : "0";

            String now    = java.time.LocalDateTime.now().toString();
            String concat = fromId + toId + amount + now + prevHash + prevNonce;
            String taHash = CryptoUtil.md5(concat);

            // ── ЕЦП відправника ───────────────────────────────
            PrivateRecord pr = em.find(PrivateRecord.class, fromId);
            String tAssign = CryptoUtil.rsaSign(pr.getPrivateKey(),
                    fromId + toId + amount + now + taHash);

            // ── Зберігаємо транзакцію та блок ─────────────────
            em.getTransaction().begin();

            Member sender = em.find(Member.class, fromId);
            Transaction tx = new Transaction(sender, fromId, toId, amount, taHash, tAssign);
            em.persist(tx);
            em.flush(); // щоб tx.getTaid() був заповнений

            BlockChainRecord block = new BlockChainRecord(tx, taHash);
            em.persist(block);

            em.getTransaction().commit();

            System.out.printf("%n[TX] Транзакція #%d створена%n", tx.getTaid());
            System.out.println("     Від:    " + fromId.substring(0, 16) + "...");
            System.out.println("     До:     " + toId.substring(0, 16) + "...");
            System.out.printf( "     Сума:   %.2f CNUCoin%n", amount);
            System.out.println("     Хеш:    " + taHash);
            System.out.println("     Статус: ⏳ Очікує підтвердження майнера");
            return tx.getTaid();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Помилка транзакції", e);
        } finally {
            em.close();
        }
    }

    public void approveTransaction(long taid, String minerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Transaction tx = em.find(Transaction.class, taid);
            if (tx == null) { System.out.println("[MINE] Транзакцію не знайдено!"); return; }

            PrivateRecord minerPr = em.find(PrivateRecord.class, minerId);
            String blockSign = CryptoUtil.rsaSign(minerPr.getPrivateKey(), taid + tx.getTaHash());

            em.getTransaction().begin();

            tx.setTaApproved(true);

            em.createQuery(
                    "UPDATE BlockChainRecord b SET b.miner.cnuCoinId = :mid, b.blockSign = :sign " +
                    "WHERE b.transaction.taid = :taid")
                    .setParameter("mid",  minerId)
                    .setParameter("sign", blockSign)
                    .setParameter("taid", taid)
                    .executeUpdate();

            Wallet from = em.find(Wallet.class, tx.getFromAddr());
            from.setBalance(from.getBalance() - tx.getTaSum());

            Wallet to = em.find(Wallet.class, tx.getToAddr());
            to.setBalance(to.getBalance() + tx.getTaSum());

            em.getTransaction().commit();

            System.out.printf("%n[MINE] Транзакція #%d підтверджена майнером %s...%n",
                    taid, minerId.substring(0, 16));
            System.out.printf("       %s... -> %s... : %.2f CNU ✓%n",
                    tx.getFromAddr().substring(0, 16),
                    tx.getToAddr().substring(0, 16),
                    tx.getTaSum());

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Помилка підтвердження", e);
        } finally {
            em.close();
        }
    }
}
