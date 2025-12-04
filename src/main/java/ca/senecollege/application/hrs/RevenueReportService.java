package ca.senecollege.application.hrs;

import ca.senecollege.application.hrs.billing.PaymentMethod;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.time.LocalDate;
import java.util.List;

public class RevenueReportService {

    public List<Object[]> getRevenue(LocalDate from, LocalDate to, String method, String notes) {

        EntityManager em = JpaUtil.getEntityManager();  // ← your actual JPA helper

        try {
            String hql = "SELECT p.id, p.amount, p.method, p.notes, p.reservation.id, p.timestamp " +
                    "FROM Payment p WHERE 1=1";

            if (from != null) hql += " AND p.timestamp >= :from";
            if (to != null) hql += " AND p.timestamp <= :to";
            if (method != null && !method.equals("ALL")) hql += " AND p.method = :method";
            if (notes != null && !notes.isEmpty()) hql += " AND p.notes LIKE :notes";

            Query query = em.createQuery(hql);

            if (from != null) query.setParameter("from", from.atStartOfDay());
            if (to != null) query.setParameter("to", to.atTime(23, 59, 59));

            if (notes != null && !notes.isEmpty()) {
                query.setParameter("notes", "%" + notes + "%");
            }

            // ===== FIX: Convert method from String → PaymentMethod ENUM =====
            if (method != null && !method.equals("ALL")) {
                PaymentMethod pm = PaymentMethod.valueOf(method);
                query.setParameter("method", pm);
            }

            return query.getResultList();

        } finally {
            em.close();
        }
    }
}
