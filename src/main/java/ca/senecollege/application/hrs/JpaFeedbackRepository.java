package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class JpaFeedbackRepository {

    public Feedback save(Feedback fb) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (fb.getId() == null) {
                em.persist(fb);
            } else {
                fb = em.merge(fb);
            }
            em.getTransaction().commit();
            return fb;
        } finally {
            em.close();
        }
    }

    public List<Feedback> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Feedback> q =
                    em.createQuery("SELECT f FROM Feedback f ORDER BY f.submittedAt DESC", Feedback.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Feedback> findByReservation(Reservation reservation) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Feedback> q =
                    em.createQuery("SELECT f FROM Feedback f WHERE f.reservation = :res ORDER BY f.submittedAt DESC",
                            Feedback.class);
            q.setParameter("res", reservation);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
