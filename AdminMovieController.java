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

public class AdminMovieController {

    private Stage stage;

    private TextField titleField, yearField, languageField, priceField;
    private CheckBox availabilityCheck;

    private ListView<Genre> genreListView;
    private TableView<ActorRole> actorTable;
    private ListView<Director> directorListView;

    private Button saveBtn, updateBtn;

    private int editingMovieId = -1; // if editing existing movie

    public AdminMovieController(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        // Movie Details
        GridPane movieDetails = new GridPane();
        movieDetails.setHgap(10);
        movieDetails.setVgap(10);

        titleField = new TextField();
        yearField = new TextField();
        languageField = new TextField();
        priceField = new TextField();
        availabilityCheck = new CheckBox("Available");
        availabilityCheck.setSelected(true);

        movieDetails.addRow(0, new Label("Title:"), titleField);
        movieDetails.addRow(1, new Label("Release Year:"), yearField);
        movieDetails.addRow(2, new Label("Language:"), languageField);
        movieDetails.addRow(3, new Label("Price:"), priceField);
        movieDetails.addRow(4, new Label("Availability:"), availabilityCheck);

        // Genre selection
        genreListView = new ListView<>();
        genreListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        loadGenres();

        VBox genreBox = new VBox(5, new Label("Select Genres:"), genreListView);

        // Actor table
        actorTable = new TableView<>();
        TableColumn<ActorRole, String> actorCol = new TableColumn<>("Actor");
        actorCol.setCellValueFactory(cell -> cell.getValue().getActorNameProperty());

        TableColumn<ActorRole, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(cell -> cell.getValue().getRoleProperty());

        TableColumn<ActorRole, Void> removeCol = new TableColumn<>("Remove");
        removeCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Remove");
            {
                btn.setOnAction(e -> actorTable.getItems().remove(getIndex()));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        actorTable.getColumns().addAll(actorCol, roleCol, removeCol);
        actorTable.setItems(FXCollections.observableArrayList());

        Button addActorBtn = new Button("Add Actor");
        addActorBtn.setOnAction(e -> showAddActorDialog());

        VBox actorBox = new VBox(5, new Label("Actors:"), actorTable, addActorBtn);

        // Director selection
        directorListView = new ListView<>();
        directorListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        loadDirectors();

        VBox directorBox = new VBox(5, new Label("Select Directors:"), directorListView);

        // Buttons
        saveBtn = new Button("Save Movie");
        saveBtn.setOnAction(e -> saveMovie());

        updateBtn = new Button("Update Movie");
        updateBtn.setOnAction(e -> updateMovie());
        updateBtn.setDisable(true);

        HBox buttonBox = new HBox(10, saveBtn, updateBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(
                new Label("Movie Details"), movieDetails,
                genreBox, actorBox, directorBox, buttonBox
        );

        Scene scene = new Scene(root, 700, 700);
        stage.setScene(scene);
        stage.setTitle("Admin Movie Management");
        stage.show();
    }

    // ====================== Load Existing Genres ======================
    private void loadGenres() {
        ObservableList<Genre> genres = FXCollections.observableArrayList();
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Genre")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                genres.add(new Genre(rs.getInt("genre_id"), rs.getString("genre_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        genreListView.setItems(genres);
    }

    // ====================== Load Existing Directors ======================
    private void loadDirectors() {
        ObservableList<Director> directors = FXCollections.observableArrayList();
        try (Connection conn = DataConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Director")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                directors.add(new Director(rs.getInt("director_id"), rs.getString("director_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        directorListView.setItems(directors);
    }

    // ====================== Add Actor Dialog ======================
    private void showAddActorDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add Actor");

        TextField actorNameField = new TextField();
        TextField roleField = new TextField();

        Button addBtn = new Button("Add");
        addBtn.setOnAction(e -> {
            String name = actorNameField.getText().trim();
            String role = roleField.getText().trim();
            if (!name.isEmpty()) {
                Actor actor = getOrCreateActor(name);
                actorTable.getItems().add(new ActorRole(actor, role));
                dialog.close();
            }
        });

        VBox vbox = new VBox(10, new Label("Actor Name:"), actorNameField,
                new Label("Role:"), roleField, addBtn);
        vbox.setPadding(new Insets(20));
        Scene scene = new Scene(vbox, 300, 200);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    // ====================== Save Movie ======================
    private void saveMovie() {
        String title = titleField.getText().trim();
        int year = Integer.parseInt(yearField.getText().trim());
        String language = languageField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        String available = availabilityCheck.isSelected() ? "Y" : "N";

        ObservableList<Genre> selectedGenres = genreListView.getSelectionModel().getSelectedItems();
        ObservableList<ActorRole> actors = actorTable.getItems();
        ObservableList<Director> selectedDirectors = directorListView.getSelectionModel().getSelectedItems();

        try (Connection conn = DataConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Insert Movie
            PreparedStatement movieStmt = conn.prepareStatement(
                    "INSERT INTO Movie(title, release_year, language, price, is_available) VALUES(?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            movieStmt.setString(1, title);
            movieStmt.setInt(2, year);
            movieStmt.setString(3, language);
            movieStmt.setDouble(4, price);
            movieStmt.setString(5, available);
            movieStmt.executeUpdate();

            ResultSet rs = movieStmt.getGeneratedKeys();
            int movieId = -1;
            if (rs.next()) movieId = rs.getInt(1);

            // Insert Genres
            PreparedStatement genreStmt = conn.prepareStatement(
                    "INSERT INTO Movie_Genre(movie_id, genre_id) VALUES(?,?)");
            for (Genre g : selectedGenres) {
                genreStmt.setInt(1, movieId);
                genreStmt.setInt(2, g.getId());
                genreStmt.addBatch();
            }
            genreStmt.executeBatch();

            // Insert Actors
            PreparedStatement actorStmt = conn.prepareStatement(
                    "INSERT INTO Movie_Actors(movie_id, actor_id, role_name) VALUES(?,?,?)");
            for (ActorRole ar : actors) {
                actorStmt.setInt(1, movieId);
                actorStmt.setInt(2, ar.getActor().getId());
                actorStmt.setString(3, ar.getRole());
                actorStmt.addBatch();
            }
            actorStmt.executeBatch();

            // Insert Directors
            PreparedStatement dirStmt = conn.prepareStatement(
                    "INSERT INTO Movie_Director(movie_id, director_id) VALUES(?,?)");
            for (Director d : selectedDirectors) {
                dirStmt.setInt(1, movieId);
                dirStmt.setInt(2, d.getId());
                dirStmt.addBatch();
            }
            dirStmt.executeBatch();

            conn.commit();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Movie added successfully!");
            alert.showAndWait();

        } catch (SQLException ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to save movie: " + ex.getMessage());
            alert.showAndWait();
        }
    }

    // ====================== Update Movie ======================
    private void updateMovie() {
        if (editingMovieId == -1) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "No movie selected to update.");
            alert.showAndWait();
            return;
        }

        String title = titleField.getText().trim();
        int year = Integer.parseInt(yearField.getText().trim());
        String language = languageField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        String available = availabilityCheck.isSelected() ? "Y" : "N";

        ObservableList<Genre> selectedGenres = genreListView.getSelectionModel().getSelectedItems();
        ObservableList<ActorRole> actors = actorTable.getItems();
        ObservableList<Director> selectedDirectors = directorListView.getSelectionModel().getSelectedItems();

        try (Connection conn = DataConnection.getConnection()) {
            conn.setAutoCommit(false);

            // ================= Update Movie Table =================
            PreparedStatement movieStmt = conn.prepareStatement(
                    "UPDATE Movie SET title=?, release_year=?, language=?, price=?, is_available=? WHERE movie_id=?"
            );
            movieStmt.setString(1, title);
            movieStmt.setInt(2, year);
            movieStmt.setString(3, language);
            movieStmt.setDouble(4, price);
            movieStmt.setString(5, available);
            movieStmt.setInt(6, editingMovieId);
            movieStmt.executeUpdate();

            // ================= Clear old relationships =================
            String[] junctions = {
                    "DELETE FROM Movie_Genre WHERE movie_id=?",
                    "DELETE FROM Movie_Actors WHERE movie_id=?",
                    "DELETE FROM Movie_Director WHERE movie_id=?"
            };

            for (String sql : junctions) {
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, editingMovieId);
                stmt.executeUpdate();
                stmt.close();
            }

            // ================= Insert new Genres =================
            PreparedStatement genreStmt = conn.prepareStatement(
                    "INSERT INTO Movie_Genre(movie_id, genre_id) VALUES(?,?)"
            );
            for (Genre g : selectedGenres) {
                genreStmt.setInt(1, editingMovieId);
                genreStmt.setInt(2, g.getId());
                genreStmt.addBatch();
            }
            genreStmt.executeBatch();
            genreStmt.close();

            // ================= Insert new Actors =================
            PreparedStatement actorStmt = conn.prepareStatement(
                    "INSERT INTO Movie_Actors(movie_id, actor_id, role_name) VALUES(?,?,?)"
            );
            for (ActorRole ar : actors) {
                actorStmt.setInt(1, editingMovieId);
                actorStmt.setInt(2, ar.getActor().getId());
                actorStmt.setString(3, ar.getRole());
                actorStmt.addBatch();
            }
            actorStmt.executeBatch();
            actorStmt.close();

            // ================= Insert new Directors =================
            PreparedStatement dirStmt = conn.prepareStatement(
                    "INSERT INTO Movie_Director(movie_id, director_id) VALUES(?,?)"
            );
            for (Director d : selectedDirectors) {
                dirStmt.setInt(1, editingMovieId);
                dirStmt.setInt(2, d.getId());
                dirStmt.addBatch();
            }
            dirStmt.executeBatch();
            dirStmt.close();

            conn.commit();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Movie updated successfully!");
            alert.showAndWait();

        } catch (SQLException ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to update movie: " + ex.getMessage());
            alert.showAndWait();
        }
    }


    // ====================== Get or Create Actor ======================
    private Actor getOrCreateActor(String name) {
        try (Connection conn = DataConnection.getConnection()) {
            // Check if actor exists
            PreparedStatement checkStmt = conn.prepareStatement("SELECT actor_id FROM Actor WHERE actor_name = ?");
            checkStmt.setString(1, name);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) return new Actor(rs.getInt("actor_id"), name);

            // Otherwise, create actor
            PreparedStatement insertStmt = conn.prepareStatement(
                    "INSERT INTO Actor(actor_name) VALUES(?)", Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, name);
            insertStmt.executeUpdate();
            rs = insertStmt.getGeneratedKeys();
            int id = -1;
            if (rs.next()) id = rs.getInt(1);
            return new Actor(id, name);

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    // ====================== Helper Classes ======================
    public static class ActorRole {
        private Actor actor;
        private String role;

        public ActorRole(Actor actor, String role) {
            this.actor = actor;
            this.role = role;
        }

        public Actor getActor() { return actor; }
        public String getRole() { return role; }

        public javafx.beans.property.SimpleStringProperty getActorNameProperty() {
            return new javafx.beans.property.SimpleStringProperty(actor.getName());
        }
        public javafx.beans.property.SimpleStringProperty getRoleProperty() {
            return new javafx.beans.property.SimpleStringProperty(role);
        }
    }

    // Minimal Genre/Actor/Director classes
    public static class Genre {
        private int id; private String name;
        public Genre(int id, String name) { this.id=id; this.name=name; }
        public int getId() { return id; }
        public String getName() { return name; }
        @Override public String toString() { return name; }
    }

    public static class Actor {
        private int id; private String name;
        public Actor(int id, String name) { this.id=id; this.name=name; }
        public int getId() { return id; }
        public String getName() { return name; }
        @Override public String toString() { return name; }
    }

    public static class Director {
        private int id; private String name;
        public Director(int id, String name) { this.id=id; this.name=name; }
        public int getId() { return id; }
        public String getName() { return name; }
        @Override public String toString() { return name; }
    }

}
