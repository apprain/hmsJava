package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import java.util.List;

public class JpaLoyaltyRepository implements LoyaltyRepository {

    @Override
    public Loyalty save(Loyalty loyalty) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Loyalty managed;
            if (loyalty.getId() == null) {
                em.persist(loyalty);
                managed = loyalty;
            } else {
                managed = em.merge(loyalty);
            }

            em.getTransaction().commit();
            return managed;
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    @Override
    public Loyalty findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Loyalty.class, id);
        } finally {
            em.close();
        }
    }

    public Loyalty findByPhone(String phone) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Loyalty> list = em.createQuery(
                            "SELECT l FROM Loyalty l WHERE l.phone = :phone",
                            Loyalty.class
                    )
                    .setParameter("phone", phone)
                    .setMaxResults(1)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Loyalty> getAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT l FROM Loyalty l ORDER BY l.lastActivityDate DESC", Loyalty.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Loyalty l = em.find(Loyalty.class, id);
            if (l != null) {
                em.getTransaction().begin();
                em.remove(l);
                em.getTransaction().commit();
            }
        } finally {
            em.close();
        }
    }
}
