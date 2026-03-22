package edu.pzks.service;

import edu.pzks.models.BlockChainRecord;
import edu.pzks.models.Transaction;
import edu.pzks.util.JpaUtil;
import jakarta.persistence.EntityManager;


import java.util.List;

public class ReportService {

    private static final String LINE = "=".repeat(74);
    private static final String DASH = "-".repeat(74);

    public void printMembers() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                    "SELECT m.cnuCoinId, m.isMiner, w.balance " +
                    "FROM Member m JOIN Wallet w ON w.cnuCoinId = m.cnuCoinId " +
                    "ORDER BY m.cnuCoinId", Object[].class)
                    .getResultList();

            System.out.println("\n" + LINE);
            System.out.println("  УЧАСНИКИ  (cnu_coin_members + e_wallet)");
            System.out.println(LINE);
            System.out.printf("  %-34s %-14s %10s%n", "CNUCoinID (MD5)", "Роль", "Баланс");
            System.out.println(DASH);
            for (Object[] r : rows) {
                String role = (Boolean) r[1] ? "Майнер" : "Клієнт";
                System.out.printf("  %-34s %-14s %9.2f CNU%n", r[0], role, r[2]);
            }
            System.out.println(LINE);
        } finally {
            em.close();
        }
    }

    public void printTransactions() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Transaction> txList = em.createQuery(
                    "FROM Transaction t ORDER BY t.taid", Transaction.class)
                    .getResultList();

            System.out.println("\n" + LINE);
            System.out.println("  ТРАНЗАКЦІЇ  (transactions)");
            System.out.println(LINE);
            for (Transaction tx : txList) {
                String status = tx.isTaApproved() ? "[ПІДТВЕРДЖЕНА]" : "[ОЧІКУЄ]";
                System.out.printf("  TX #%-4d  [%s]  %s%n",
                        tx.getTaid(), tx.getTaDate().toString().substring(0, 19), status);
                System.out.println("     Від:  " + tx.getFromAddr());
                System.out.println("     До:   " + tx.getToAddr());
                System.out.printf( "     Сума: %.2f CNUCoin%n", tx.getTaSum());
                System.out.println("     Хеш:  " + tx.getTaHash());
                System.out.println();
            }
            System.out.println(LINE);
        } finally {
            em.close();
        }
    }

    public void printBlockChain() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<BlockChainRecord> blocks = em.createQuery(
                    "FROM BlockChainRecord b ORDER BY b.rowId", BlockChainRecord.class)
                    .getResultList();

            System.out.println("\n" + LINE);
            System.out.println("  БЛОКЧЕЙН  (blockchain)");
            System.out.println(LINE);
            for (BlockChainRecord b : blocks) {
                String minerId = b.getMiner() != null
                        ? b.getMiner().getCnuCoinId().substring(0, 16) + "..."
                        : "PENDING";
                System.out.printf("  Блок #%-3d  ->  TX #%d%n", b.getRowId(),
                        b.getTransaction().getTaid());
                System.out.println("     Хеш:    " + b.getBlockchainHash());
                System.out.println("     Nonce:  " + b.getNonce());
                System.out.println("     Майнер: " + minerId);
                System.out.println("     Час:    " + b.getDateTime());
                System.out.println();
            }
            System.out.println(LINE);
        } finally {
            em.close();
        }
    }
}
