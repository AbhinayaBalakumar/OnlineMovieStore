package com.example.demo4;

import java.util.Date;

public class Review {
    private int reviewId;
    private int customerId;
    private int movieId;
    private int rating;
    private String reviewText;
    private Date reviewDate;
    private String moderationStatus;

    public Review(int reviewId, int customerId, int movieId, int rating,
                  String reviewText, Date reviewDate, String moderationStatus) {
        this.reviewId = reviewId;
        this.customerId = customerId;
        this.movieId = movieId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.reviewDate = reviewDate;
        this.moderationStatus = moderationStatus;
    }

    // Getters
    public int getReviewId() { return reviewId; }
    public int getCustomerId() { return customerId; }
    public int getMovieId() { return movieId; }
    public int getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public Date getReviewDate() { return reviewDate; }
    public String getModerationStatus() { return moderationStatus; }

    @Override
    public String toString() {
        return String.format("Review[id=%d, customer=%d, movie=%d, rating=%d, status=%s]",
                reviewId, customerId, movieId, rating, moderationStatus);
    }
}
