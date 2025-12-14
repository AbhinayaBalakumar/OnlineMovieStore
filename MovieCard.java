package com.example.demo4;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MovieCard {
    private int movieId;
    private String title;
    private int releaseYear;
    private String language;
    private double price;
    private String isAvailable;
    private String genres;
    private String directors;
    private String actors;
    private String customerEmail;
    private VBox cardView;

    public MovieCard(int id, String title, int year, String language, double price, String isAvailable,
                     String genres, String directors, String actors, String customerEmail) {
        this.movieId = id;
        this.title = title;
        this.releaseYear = year;
        this.language = language;
        this.price = price;
        this.isAvailable = isAvailable;
        this.genres = genres;
        this.directors = directors;
        this.actors = actors;
        this.customerEmail = customerEmail;
        createCard();
    }

    private void createCard() {
        cardView = new VBox(8);
        cardView.setPadding(new Insets(15));
        cardView.setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #cccccc; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);"
        );

        // Title
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Movie Details
        VBox detailsBox = new VBox(5);
        detailsBox.getChildren().addAll(
                new Label("Year: " + releaseYear),
                new Label("Language: " + language),
                new Label("Genres: " + (genres.isEmpty() ? "N/A" : genres)),
                new Label("Directors: " + (directors.isEmpty() ? "N/A" : directors)),
                new Label("Actors: " + (actors.isEmpty() ? "N/A" : actors))
        );

        // Bottom Box (price, availability, buttons)
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(Pos.CENTER_LEFT);

        Label priceLabel = new Label(String.format("$%.2f", price));
        priceLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2196F3;");

        Label availLabel = new Label(isAvailable.equalsIgnoreCase("Y") ? "Available" : "Out of Stock");
        availLabel.setPadding(new Insets(3, 8, 3, 8));
        availLabel.setStyle(
                isAvailable.equalsIgnoreCase("Y")
                        ? "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 3;"
                        : "-fx-background-color: #f44336; -fx-text-fill: white; -fx-background-radius: 3;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addToCartBtn = new Button("Add to Cart");
        addToCartBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-padding: 8 15 8 15; -fx-background-radius: 3;");
        addToCartBtn.setOnAction(e -> addToCart());
        if (!isAvailable.equalsIgnoreCase("Y")) addToCartBtn.setDisable(true);

        Button wishlistBtn = new Button("♡ Add to Wishlist");
        wishlistBtn.setStyle("-fx-background-color: #FF4081; -fx-text-fill: white; -fx-padding: 8 15 8 15; -fx-background-radius: 3;");
        wishlistBtn.setOnAction(e -> addToWishlist());

        Button reviewBtn = new Button("✎ Add Review");
        reviewBtn.setStyle("-fx-background-color: #FFC107; -fx-text-fill: black; -fx-padding: 8 15 8 15; -fx-background-radius: 3;");
        reviewBtn.setOnAction(e -> addReview());

        bottomBox.getChildren().addAll(priceLabel, availLabel, spacer, addToCartBtn, wishlistBtn, reviewBtn);

        // Review Section
        VBox reviewBox = new VBox(5);
        reviewBox.setPadding(new Insets(10, 0, 0, 0));
        Label avgRatingLabel = new Label("Average Rating: " + getAverageRating() + " ★");
        avgRatingLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");
        reviewBox.getChildren().add(avgRatingLabel);

        cardView.getChildren().addAll(titleLabel, detailsBox, bottomBox, reviewBox);
    }

    private void addToCart() {
        boolean available = isAvailable.equalsIgnoreCase("Y");
        Movie movie = new Movie(movieId, title, releaseYear, language, price, available);
        CartManager.getInstance().addMovie(movie);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Added to Cart");
        alert.setHeaderText(null);
        alert.setContentText(title + " has been added to your cart!\nTotal items: " +
                CartManager.getInstance().getItemCount());
        alert.showAndWait();
    }

    private void addToWishlist() {
        try {
            // 1. Get customer ID from email
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("SELECT customer_id FROM Customer WHERE email = ?");
            stmt.setString(1, customerEmail);
            ResultSet rs = stmt.executeQuery();

            int customerId = -1;
            if (rs.next()) customerId = rs.getInt("customer_id");

            rs.close();
            stmt.close();

            if (customerId == -1) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Unable to find customer ID.");
                a.showAndWait();
                return;
            }

            // 2. Fetch list of wishlists for popup
            stmt = conn.prepareStatement("SELECT wishlist_id, wishlist_name FROM Wishlist WHERE customer_id = ?");
            stmt.setInt(1, customerId);
            rs = stmt.executeQuery();

            ListView<WishlistItem> listView = new ListView<>();
            while (rs.next()) {
                int wid = rs.getInt("wishlist_id");
                String wname = rs.getString("wishlist_name");
                listView.getItems().add(new WishlistItem(wid, wname));
            }
            rs.close();
            stmt.close();

            if (listView.getItems().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("No Wishlists");
                alert.setHeaderText(null);
                alert.setContentText("You have no wishlists.\nCreate one in your Wishlist page.");
                alert.showAndWait();
                return;
            }

            // 3. Build popup window
            Stage popup = new Stage();
            popup.setTitle("Select Wishlist");
            popup.setResizable(false);

            VBox box = new VBox(15);
            box.setPadding(new Insets(15));

            Label lbl = new Label("Choose a wishlist to add this movie:");
            lbl.setStyle("-fx-font-weight: bold;");

            Button addBtn = new Button("Add");
            addBtn.setStyle("-fx-background-color:#4CAF50; -fx-text-fill:white; -fx-padding:8 16;");

            addBtn.setOnAction(ev -> {
                WishlistItem selected = listView.getSelectionModel().getSelectedItem();
                if (selected == null) return;

                try {
                    PreparedStatement insert = conn.prepareStatement(
                            "INSERT INTO Wishlist_Movies (wishlist_id, movie_id) VALUES (?, ?)"
                    );
                    insert.setInt(1, selected.wishlistId());
                    insert.setInt(2, movieId);

                    insert.executeUpdate();
                    insert.close();

                    Alert ok = new Alert(Alert.AlertType.INFORMATION,
                            "Added to '" + selected.name() + "'!");
                    ok.showAndWait();
                    popup.close();

                } catch (Exception ex) {
                    // Duplicate movie in wishlist → key violation
                    Alert err = new Alert(Alert.AlertType.ERROR,
                            "This movie is already in that wishlist.");
                    err.showAndWait();
                }
            });

            box.getChildren().addAll(lbl, listView, addBtn);

            Scene sc = new Scene(box, 300, 350);
            popup.setScene(sc);
            popup.showAndWait();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Helper record for list view
    private record WishlistItem(int wishlistId, String name) {
        @Override
        public String toString() {
            return name;
        }
    }


    private void addReview() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Review");
        dialog.setHeaderText("Write your review for " + title);
        dialog.setContentText("Your review:");

        dialog.showAndWait().ifPresent(reviewText -> {
            try {
                Connection conn = DataConnection.getConnection();
                // Get customer ID
                PreparedStatement stmt = conn.prepareStatement("SELECT customer_id FROM Customer WHERE email = ?");
                stmt.setString(1, customerEmail);
                ResultSet rs = stmt.executeQuery();
                int customerId = -1;
                if (rs.next()) customerId = rs.getInt("customer_id");
                rs.close();
                stmt.close();

                if (customerId != -1) {
                    stmt = conn.prepareStatement("INSERT INTO Review(customer_id, movie_id, rating, review_text) VALUES (?, ?, ?, ?)");
                    stmt.setInt(1, customerId);
                    stmt.setInt(2, movieId);

                    // For simplicity, ask rating in another dialog
                    TextInputDialog ratingDialog = new TextInputDialog("5");
                    ratingDialog.setTitle("Rating");
                    ratingDialog.setHeaderText("Rate " + title + " (1-5 stars)");
                    ratingDialog.setContentText("Rating:");

                    final PreparedStatement finalStmt = stmt;

                    ratingDialog.showAndWait().ifPresent(r -> {
                        try {
                            int rating = Integer.parseInt(r);
                            finalStmt.setInt(3, rating);
                            finalStmt.setString(4, reviewText);
                            finalStmt.executeUpdate();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });


                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Review Added");
                    alert.setHeaderText(null);
                    alert.setContentText("Your review has been submitted!");
                    alert.showAndWait();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Review Error");
                alert.setHeaderText("Could not add review");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        });
    }

    private double getAverageRating() {
        double avg = 0;
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("SELECT AVG(rating) as avg_rating FROM Review WHERE movie_id = ?");
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) avg = rs.getDouble("avg_rating");
            rs.close();
            stmt.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return Math.round(avg * 10.0) / 10.0; // Round to 1 decimal
    }

    public VBox getView() {
        return cardView;
    }

}
