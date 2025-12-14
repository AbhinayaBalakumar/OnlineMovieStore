/**
 * CustomerController class manages the customer dashboard interface
 * for browsing, searching, and filtering movies in the movie store application.
 * It provides functionality for viewing movie details, adding to cart,
 * managing wishlist, and user logout.
 */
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

public class CustomerController {
    // Instance variables to store customer and UI state
    private final int customerId;        // Unique identifier for the customer
    private Stage stage;                 // Primary application stage
    private String customerEmail;        // Customer's email for display purposes
    private VBox movieContainer;         // Container for displaying movie cards
    private TextField searchField;       // Search input field
    private Label statusLabel;           // Label to show search/filter status

    /**
     * Constructor to initialize the CustomerController with stage and customer information
     *
     * @param stage The primary stage of the application
     * @param customerId The unique ID of the logged-in customer
     * @param email The email address of the logged-in customer
     */
    public CustomerController(Stage stage, int customerId, String email) {
        this.stage = stage;
        this.customerId = customerId;
        this.customerEmail = email;
    }

    /**
     * Displays the customer dashboard interface with header, search bar, and movie listings
     * This is the main method that sets up the entire customer view
     */
    public void show() {
        // Header Section - Contains welcome message, cart, wishlist, and logout buttons
        HBox header = createHeader();

        // Search Bar - Provides search and filter functionality
        HBox searchBar = createSearchBar();

        // Movie Container - VBox to hold all movie cards with spacing and padding
        movieContainer = new VBox(10);
        movieContainer.setPadding(new Insets(10));

        // Scroll pane to enable scrolling through movie listings
        ScrollPane scroll = new ScrollPane(movieContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: #f5f5f5;");

        // Status Label - Shows search results count or filter status
        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #666666;");

        // Load movies initially with no search query (show all movies)
        loadMovies(null);

        // Main Layout - Arrange all components vertically
        VBox root = new VBox(15, header, searchBar, statusLabel, scroll);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Create scene and set it on the stage
        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.setTitle("Customer Dashboard - Movie Store");
        stage.show();
    }

    /**
     * Creates the header section containing welcome message, cart, wishlist, and logout buttons
     *
     * @return HBox containing the header components
     */
    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setPadding(new Insets(10));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #2196F3; -fx-background-radius: 5;");

        // Welcome label showing customer's email
        Label welcome = new Label("Welcome, " + customerEmail);
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Spacer to push buttons to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Cart button to view shopping cart
        Button cartBtn = new Button("🛒 View Cart");
        cartBtn.setStyle(
                "-fx-background-color: white; " +
                        "-fx-text-fill: #2196F3; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 15 8 15; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        cartBtn.setOnAction(e -> viewCart());

        // Wishlist button to manage favorite movies
        Button wishlistBtn = new Button("Wishlist");
        wishlistBtn.setStyle(
                "-fx-background-color: #9C27B0; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 8 15; " +
                        "-fx-background-radius: 4; " +
                        "-fx-cursor: hand;"
        );
        wishlistBtn.setOnAction(e -> openWishlist());

        // Logout button to exit the application
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: #f44336; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 8 15 8 15; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> logout());

        // Add all components to header
        header.getChildren().addAll(welcome, spacer, cartBtn, wishlistBtn, logoutBtn);

        return header;
    }

    /**
     * Creates the search bar with search field, buttons, and filter dropdown
     *
     * @return HBox containing search and filter components
     */
    private HBox createSearchBar() {
        HBox searchBar = new HBox(10);
        searchBar.setPadding(new Insets(10));
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");

        // Search label
        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        // Search input field
        searchField = new TextField();
        searchField.setPromptText("Search by title or language...");
        searchField.setPrefWidth(300);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Search button to execute search
        Button searchBtn = new Button("Search");
        searchBtn.setStyle(
                "-fx-background-color: #2196F3; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 5 15 5 15; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        searchBtn.setOnAction(e -> loadMovies(searchField.getText()));

        // Clear button to reset search and show all movies
        Button clearBtn = new Button("Clear");
        clearBtn.setStyle(
                "-fx-background-color: #757575; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 5 15 5 15; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        clearBtn.setOnAction(e -> {
            searchField.clear();
            loadMovies(null);
        });

        // Filter dropdown for additional filtering options
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All Movies", "Available Only", "By Language");
        filterBox.setValue("All Movies");
        filterBox.setOnAction(e -> applyFilter(filterBox.getValue()));

        // Add all components to search bar
        searchBar.getChildren().addAll(searchLabel, searchField, searchBtn, clearBtn, filterBox);
        return searchBar;
    }

    /**
     * Loads movies from the database based on search query
     * Displays movies in the movie container with detailed information
     *
     * @param searchQuery The search string to filter movies by title or language
     */
    private void loadMovies(String searchQuery) {
        // Clear existing movie cards
        movieContainer.getChildren().clear();

        try {
            Connection conn = DataConnection.getConnection();

            // Base SQL query with joins to get movie details including genres, directors, and actors
            String sql = "SELECT m.movie_id, m.title, m.release_year, m.language, m.price, m.is_available, " +
                    "LISTAGG(g.genre_name, ', ') WITHIN GROUP (ORDER BY g.genre_name) AS genres, " +
                    "LISTAGG(d.director_name, ', ') WITHIN GROUP (ORDER BY d.director_name) AS directors, " +
                    "LISTAGG(a.actor_name, ', ') WITHIN GROUP (ORDER BY a.actor_name) AS actors " +
                    "FROM Movie m " +
                    "LEFT JOIN Movie_Genre mg ON m.movie_id = mg.movie_id " +
                    "LEFT JOIN Genre g ON mg.genre_id = g.genre_id " +
                    "LEFT JOIN Movie_Director md ON m.movie_id = md.movie_id " +
                    "LEFT JOIN Director d ON md.director_id = d.director_id " +
                    "LEFT JOIN Movie_Actors ma ON m.movie_id = ma.movie_id " +
                    "LEFT JOIN Actor a ON ma.actor_id = a.actor_id ";

            // Add WHERE clause if search query is provided
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                sql += "WHERE LOWER(m.title) LIKE ? OR LOWER(m.language) LIKE ? ";
            }

            // Complete SQL with grouping and ordering
            sql += "GROUP BY m.movie_id, m.title, m.release_year, m.language, m.price, m.is_available " +
                    "ORDER BY m.title";

            PreparedStatement stmt = conn.prepareStatement(sql);

            // Set search parameters if query exists
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                String searchPattern = "%" + searchQuery.toLowerCase() + "%";
                stmt.setString(1, searchPattern);
                stmt.setString(2, searchPattern);
            }

            ResultSet rs = stmt.executeQuery();

            // Process results and create movie cards
            int count = 0;
            while (rs.next()) {
                // Create MovieCard for each movie result
                MovieCard card = new MovieCard(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getInt("release_year"),
                        rs.getString("language"),
                        rs.getDouble("price"),
                        rs.getString("is_available"),
                        rs.getString("genres") != null ? rs.getString("genres") : "",
                        rs.getString("directors") != null ? rs.getString("directors") : "",
                        rs.getString("actors") != null ? rs.getString("actors") : "",
                        customerEmail  // Pass customer email for cart operations
                );
                movieContainer.getChildren().add(card.getView());
                count++;
            }

            // Handle case when no movies are found
            if (count == 0) {
                Label noMovies = new Label("No movies found");
                noMovies.setStyle("-fx-font-size: 16px; -fx-text-fill: #999999; -fx-padding: 20;");
                movieContainer.getChildren().add(noMovies);
                statusLabel.setText("");
            } else {
                statusLabel.setText("Showing " + count + " movie(s)");
            }

            // Clean up database resources
            rs.close();
            stmt.close();

        } catch (Exception ex) {
            // Handle database errors
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to Load Movies");
            alert.setContentText("Could not connect to database: " + ex.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Applies additional filters to the movie listing
     * Currently supports "Available Only" filter
     *
     * @param filterType The type of filter to apply
     */
    private void applyFilter(String filterType) {
        movieContainer.getChildren().clear();

        try {
            Connection conn = DataConnection.getConnection();
            String sql = "SELECT * FROM MOVIE";

            // Add availability filter if selected
            if (filterType.equals("Available Only")) {
                sql += " WHERE is_available = 'Y'";
            }

            sql += " ORDER BY title";

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                int movieId = rs.getInt("movie_id");

                // Fetch genres for the current movie
                String genreSql = "SELECT g.genre_name FROM Genre g " +
                        "JOIN Movie_Genre mg ON g.genre_id = mg.genre_id " +
                        "WHERE mg.movie_id = ?";
                PreparedStatement genreStmt = conn.prepareStatement(genreSql);
                genreStmt.setInt(1, movieId);
                ResultSet genreRs = genreStmt.executeQuery();
                StringBuilder genresBuilder = new StringBuilder();
                while (genreRs.next()) {
                    if (genresBuilder.length() > 0) genresBuilder.append(", ");
                    genresBuilder.append(genreRs.getString("genre_name"));
                }
                genreRs.close();
                genreStmt.close();
                String genres = genresBuilder.toString();

                // Fetch directors for the current movie
                String directorSql = "SELECT d.director_name FROM Director d " +
                        "JOIN Movie_Director md ON d.director_id = md.director_id " +
                        "WHERE md.movie_id = ?";
                PreparedStatement directorStmt = conn.prepareStatement(directorSql);
                directorStmt.setInt(1, movieId);
                ResultSet directorRs = directorStmt.executeQuery();
                StringBuilder directorsBuilder = new StringBuilder();
                while (directorRs.next()) {
                    if (directorsBuilder.length() > 0) directorsBuilder.append(", ");
                    directorsBuilder.append(directorRs.getString("director_name"));
                }
                directorRs.close();
                directorStmt.close();
                String directors = directorsBuilder.toString();

                // Fetch actors for the current movie
                String actorSql = "SELECT a.actor_name FROM Actor a " +
                        "JOIN Movie_Actors ma ON a.actor_id = ma.actor_id " +
                        "WHERE ma.movie_id = ?";
                PreparedStatement actorStmt = conn.prepareStatement(actorSql);
                actorStmt.setInt(1, movieId);
                ResultSet actorRs = actorStmt.executeQuery();
                StringBuilder actorsBuilder = new StringBuilder();
                while (actorRs.next()) {
                    if (actorsBuilder.length() > 0) actorsBuilder.append(", ");
                    actorsBuilder.append(actorRs.getString("actor_name"));
                }
                actorRs.close();
                actorStmt.close();
                String actors = actorsBuilder.toString();

                // Create movie card with all fetched details
                MovieCard card = new MovieCard(
                        movieId,
                        rs.getString("title"),
                        rs.getInt("release_year"),
                        rs.getString("language"),
                        rs.getDouble("price"),
                        rs.getString("is_available"),
                        genres,
                        directors,
                        actors,
                        customerEmail
                );

                movieContainer.getChildren().add(card.getView());
                count++;
            }

            // Update status label with filter information
            statusLabel.setText("Showing " + count + " movie(s) - Filter: " + filterType);

            // Clean up database resources
            rs.close();
            stmt.close();

        } catch (Exception ex) {
            // Handle database errors
            ex.printStackTrace();
        }
    }

    /**
     * Opens the shopping cart view
     */
    private void viewCart() {
        ViewCartController cartController = new ViewCartController(stage, customerEmail);
        cartController.show();
    }

    /**
     * Handles user logout with confirmation dialog
     */
    private void logout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.setContentText("You will be returned to the login screen.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Close the application (could navigate to login screen instead)
                stage.close();
            }
        });
    }

    /**
     * Opens the wishlist management view
     */
    private void openWishlist() {
        WishlistController controller = new WishlistController(stage, customerId, customerEmail);
        controller.show();
    }
}