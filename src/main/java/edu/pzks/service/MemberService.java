package edu.pzks.service;

import edu.pzks.models.Member;
import edu.pzks.models.PrivateRecord;
import edu.pzks.models.Wallet;
import edu.pzks.util.CryptoUtil;
import edu.pzks.util.JpaUtil;
import jakarta.persistence.EntityManager;


import java.security.KeyPair;


public class MemberService {
    public String register(String name, double initialBalance, boolean isMiner) {
        System.out.printf("%n[REG] Реєстрація: %-8s | Майнер: %-5s | Баланс: %.2f%n",
                name, isMiner, initialBalance);

        KeyPair keyPair = CryptoUtil.generateRsaKeyPair();
        String pubHex   = CryptoUtil.toHex(keyPair.getPublic().getEncoded());
        String privHex  = CryptoUtil.toHex(keyPair.getPrivate().getEncoded());
        String userId   = CryptoUtil.md5(pubHex);

        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Member member = new Member(userId, pubHex, isMiner);
            em.persist(member);

            em.persist(new PrivateRecord(member, privHex, pubHex));
            em.persist(new Wallet(member, initialBalance));

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Помилка реєстрації: " + name, e);
        } finally {
            em.close();
        }

        System.out.println("   ID (MD5): " + userId);
        System.out.printf("   Баланс  : %.2f CNUCoin%n", initialBalance);
        return userId;
    }
}
