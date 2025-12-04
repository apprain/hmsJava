package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class JpaReservationAddOnRepository {

    public AddOn save(AddOn addOn) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (addOn.getId() == null) {
                em.persist(addOn);
            } else {
                addOn = em.merge(addOn);
            }
            em.getTransaction().commit();
            return addOn;
        } finally {
            em.close();
        }
    }

    public List<AddOn> findByReservation(Reservation reservation) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<AddOn> q = em.createQuery(
                    "SELECT a FROM AddOn a WHERE a.reservation = :res",
                    AddOn.class
            );
            q.setParameter("res", reservation);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public void deleteByReservation(Reservation reservation) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM AddOn a WHERE a.reservation = :res")
                    .setParameter("res", reservation)
                    .executeUpdate();
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }


}
