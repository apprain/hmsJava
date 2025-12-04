package ca.senecollege.application.hrs;

import java.util.List;

public class FeedbackService {

    private final JpaFeedbackRepository repo = new JpaFeedbackRepository();

    public Feedback save(Feedback fb) {
        return repo.save(fb);
    }

    public List<Feedback> findAll() {
        return repo.findAll();
    }

    public List<Feedback> findByReservation(Reservation reservation) {
        return repo.findByReservation(reservation);
    }
}
