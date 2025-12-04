package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;

import java.util.List;

public class JpaAddOnRepository implements AddOnRepository {

    @Override
    public AddOn save(AddOn addOn) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            AddOn managed;
            if (addOn.getId() == null) {
                em.persist(addOn);
                managed = addOn;
            } else {
                managed = em.merge(addOn);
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
    public List<AddOn> findByReservation(Reservation reservation) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT a FROM AddOn a WHERE a.reservation = :res",
                            AddOn.class)
                    .setParameter("res", reservation)
                    .getResultList();
        } finally {
            em.close();
        }
    }


}
