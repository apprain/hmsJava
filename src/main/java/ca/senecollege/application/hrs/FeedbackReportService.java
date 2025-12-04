package ca.senecollege.application.hrs;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
public class FeedbackReportService {

    public List<Feedback> getFeedback(String sentiment, Integer minRating) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            String hql = "SELECT f FROM Feedback f WHERE 1=1";

            if (sentiment != null && !sentiment.equals("ALL")) {
                hql += " AND f.sentiment = :sentiment";
            }

            if (minRating != null) {
                hql += " AND f.rating >= :rating";
            }

            var q = em.createQuery(hql, Feedback.class);

            if (sentiment != null && !sentiment.equals("ALL")) q.setParameter("sentiment", sentiment);
            if (minRating != null) q.setParameter("rating", minRating);

            return q.getResultList();

        } finally {
            em.close();
        }
    }

}
