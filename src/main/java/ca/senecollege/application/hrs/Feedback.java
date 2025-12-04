package ca.senecollege.application.hrs;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String comments;

    private int rating;

    private LocalDateTime submittedAt = LocalDateTime.now();

    // NEW: sentiment tag (POSITIVE / NEUTRAL / NEGATIVE)
    private String sentiment;

    // guest_id = reservation.id  (Option A)
    @ManyToOne
    @JoinColumn(name = "guest_id")
    private Reservation reservation;

    public Feedback() {}

    // getters & setters
    public Long getId() { return id; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    public String getSentiment() { return sentiment; }
    public String getGuestName() { return "Jhon"; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }
}
