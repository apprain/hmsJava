package ca.senecollege.application.hrs;

import java.util.List;

public interface FeedbackRepository {

    Feedback save(Feedback feedback);

    List<Feedback> findAll();
}
