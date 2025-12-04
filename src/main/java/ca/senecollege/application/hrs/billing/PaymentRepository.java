package ca.senecollege.application.hrs.billing;

import ca.senecollege.application.hrs.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class PaymentRepository {

    public Payment save(Payment payment) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(payment);
            em.getTransaction().commit();
            return payment;
        } finally {
            em.close();
        }
    }

    public List<Payment> findByReservation(Long reservationId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Payment> q = em.createQuery(
                    "SELECT p FROM Payment p WHERE p.reservationId = :id", Payment.class);
            q.setParameter("id", reservationId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public double getTotalPaid(Long reservationId) {
        List<Payment> payments = findByReservation(reservationId);
        return payments.stream().mapToDouble(Payment::getAmount).sum();
    }
}
