package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Simple JPA utility to provide a singleton EntityManagerFactory.
 * You can use this in your services / repositories when you
 * want to start persisting entities to MySQL.
 */
public class JpaUtil {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("rezaInnsPU");

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}