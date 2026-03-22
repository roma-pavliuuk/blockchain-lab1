package edu.pzks.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Singleton для EntityManagerFactory.
 * Відкриває/закриває EntityManager для кожної операції.
 */
public class JpaUtil {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("cnucoin-pu");

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    public static void close() {
        if (EMF.isOpen()) EMF.close();
    }
}
