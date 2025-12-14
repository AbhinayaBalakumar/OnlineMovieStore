package com.example.demo4;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.*;

// ==================== WISHLIST MANAGER ====================
class WishlistManager {
    private static WishlistManager instance;

    private WishlistManager() {}

    public static WishlistManager getInstance() {
        if (instance == null) {
            instance = new WishlistManager();
        }
        return instance;
    }

    public ObservableList<Wishlist> getCustomerWishlists(int customerId) {
        ObservableList<Wishlist> wishlists = FXCollections.observableArrayList();
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT w.wishlist_id, w.wishlist_name, w.created_date, w.is_public, " +
                            "COUNT(wm.movie_id) as movie_count " +
                            "FROM Wishlist w " +
                            "LEFT JOIN Wishlist_Movies wm ON w.wishlist_id = wm.wishlist_id " +
                            "WHERE w.customer_id = ? " +
                            "GROUP BY w.wishlist_id, w.wishlist_name, w.created_date, w.is_public " +
                            "ORDER BY w.created_date DESC"
            );
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                wishlists.add(new Wishlist(
                        rs.getInt("wishlist_id"),
                        rs.getString("wishlist_name"),
                        rs.getDate("created_date").toString(),
                        "Y".equals(rs.getString("is_public")),
                        rs.getInt("movie_count")
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return wishlists;
    }

    public ObservableList<WishlistMovie> getWishlistMovies(int wishlistId) {
        ObservableList<WishlistMovie> movies = FXCollections.observableArrayList();
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT m.movie_id, m.title, m.release_year, m.language, m.price, " +
                            "m.is_available, wm.added_date " +
                            "FROM Movie m " +
                            "JOIN Wishlist_Movies wm ON m.movie_id = wm.movie_id " +
                            "WHERE wm.wishlist_id = ? " +
                            "ORDER BY wm.added_date DESC"
            );
            stmt.setInt(1, wishlistId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                movies.add(new WishlistMovie(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getInt("release_year"),
                        rs.getString("language"),
                        rs.getDouble("price"),
                        "Y".equals(rs.getString("is_available")),
                        rs.getDate("added_date").toString()
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return movies;
    }

    public boolean createWishlist(int customerId, String name, boolean isPublic) {
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO Wishlist (customer_id, wishlist_name, is_public) VALUES (?, ?, ?)"
            );
            stmt.setInt(1, customerId);
            stmt.setString(2, name);
            stmt.setString(3, isPublic ? "Y" : "N");
            stmt.executeUpdate();
            stmt.close();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean addMovieToWishlist(int wishlistId, int movieId) {
        try {
            Connection conn = DataConnection.getConnection();

            // Check if movie already in wishlist
            PreparedStatement checkStmt = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Wishlist_Movies WHERE wishlist_id = ? AND movie_id = ?"
            );
            checkStmt.setInt(1, wishlistId);
            checkStmt.setInt(2, movieId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                rs.close();
                checkStmt.close();
                return false; // Already in wishlist
            }
            rs.close();
            checkStmt.close();

            // Add to wishlist
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO Wishlist_Movies (wishlist_id, movie_id) VALUES (?, ?)"
            );
            stmt.setInt(1, wishlistId);
            stmt.setInt(2, movieId);
            stmt.executeUpdate();
            stmt.close();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean removeMovieFromWishlist(int wishlistId, int movieId) {
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM Wishlist_Movies WHERE wishlist_id = ? AND movie_id = ?"
            );
            stmt.setInt(1, wishlistId);
            stmt.setInt(2, movieId);
            stmt.executeUpdate();
            stmt.close();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean deleteWishlist(int wishlistId) {
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM Wishlist WHERE wishlist_id = ?"
            );
            stmt.setInt(1, wishlistId);
            stmt.executeUpdate();
            stmt.close();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}

// ==================== WISHLIST DATA CLASSES ====================
class Wishlist {
    private int id;
    private String name;
    private String createdDate;
    private boolean isPublic;
    private int movieCount;

    public Wishlist(int id, String name, String createdDate, boolean isPublic, int movieCount) {
        this.id = id;
        this.name = name;
        this.createdDate = createdDate;
        this.isPublic = isPublic;
        this.movieCount = movieCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCreatedDate() { return createdDate; }
    public boolean isPublic() { return isPublic; }
    public String getIsPublic() { return isPublic ? "Public" : "Private"; }
    public int getMovieCount() { return movieCount; }
}

class WishlistMovie {
    private int movieId;
    private String title;
    private int releaseYear;
    private String language;
    private double price;
    private boolean isAvailable;
    private String addedDate;

    public WishlistMovie(int movieId, String title, int releaseYear, String language,
                         double price, boolean isAvailable, String addedDate) {
        this.movieId = movieId;
        this.title = title;
        this.releaseYear = releaseYear;
        this.language = language;
        this.price = price;
        this.isAvailable = isAvailable;
        this.addedDate = addedDate;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public int getReleaseYear() { return releaseYear; }
    public String getLanguage() { return language; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }
    public String getIsAvailable() { return isAvailable ? "Yes" : "No"; }
    public String getAddedDate() { return addedDate; }
}

