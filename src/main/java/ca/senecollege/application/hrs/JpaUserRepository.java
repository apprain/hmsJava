package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class JpaUserRepository implements UserRepository {

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<UserAccount> result = em.createQuery(
                            "SELECT u FROM UserAccount u WHERE LOWER(u.username) = LOWER(:username)",
                            UserAccount.class)
                    .setParameter("username", username)
                    .getResultList();

            if (result.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(result.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public UserAccount save(UserAccount user) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            UserAccount managed;
            if (user.getId() == null) {
                em.persist(user);
                managed = user;
            } else {
                managed = em.merge(user);
            }

            em.getTransaction().commit();
            return managed;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    @Override
    public List<UserAccount> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM UserAccount u", UserAccount.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
