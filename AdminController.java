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
import java.time.LocalDate;

public class AdminController {
    private Stage stage;
    private String adminEmail;
    private int adminId;

    public AdminController(Stage stage, String email) {
        this.stage = stage;
        this.adminEmail = email;
        this.adminId = getAdminId(email);
    }

    private int getAdminId(String email) {
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT admin_id FROM Administrator WHERE email = ?"
            );
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("admin_id");
                rs.close();
                stmt.close();
                return id;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    public void show() {
        HBox header = createHeader();

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab userTab = new Tab("User Management");
        userTab.setContent(createUserManagementTab());

        Tab movieTab = new Tab("Movie Management");
        movieTab.setContent(createMovieManagementTab());

        Tab orderTab = new Tab("Order Management");
        orderTab.setContent(createOrderManagementTab());

        Tab reviewTab = new Tab("Review Management");
        reviewTab.setContent(createReviewManagementTab());

        Tab activityTab = new Tab("Activity Logs");
        activityTab.setContent(createActivityLogsTab());

        tabPane.getTabs().addAll(userTab, movieTab, orderTab, reviewTab, activityTab);

        VBox root = new VBox(10, header, tabPane);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f5f5f5;");

        Scene scene = new Scene(root, 1100, 700);
        stage.setScene(scene);
        stage.setTitle("Admin Dashboard");
        stage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setPadding(new Insets(10));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #2196F3; -fx-background-radius: 5;");

        Label welcome = new Label("👨‍💼 Admin: " + adminEmail);
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: #f44336; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 8 15 8 15; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> logout());

        header.getChildren().addAll(welcome, spacer, logoutBtn);
        return header;
    }

    // ==================== USER MANAGEMENT ====================
    private VBox createUserManagementTab() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        Label title = new Label("Customer Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Customer> userTable = new TableView<>();
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Customer, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getId()).asObject());

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getName()));

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getEmail()));

        TableColumn<Customer, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getStatus()));

        TableColumn<Customer, String> dateCol = new TableColumn<>("Created");
        dateCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getCreationDate()));

        TableColumn<Customer, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<Customer, Void>() {
            private final Button suspendBtn = new Button("Suspend");
            private final Button activateBtn = new Button("Activate");
            private final HBox actionBox = new HBox(5, suspendBtn, activateBtn);

            {
                suspendBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");
                activateBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand;");

                suspendBtn.setOnAction(e -> {
                    Customer customer = getTableView().getItems().get(getIndex());
                    performUserAction(customer, "Suspended", "suspend");
                    loadCustomers(userTable);
                });

                activateBtn.setOnAction(e -> {
                    Customer customer = getTableView().getItems().get(getIndex());
                    performUserAction(customer, "Active", "activate");
                    loadCustomers(userTable);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Customer customer = getTableView().getItems().get(getIndex());
                    if ("Suspended".equals(customer.getStatus())) {
                        suspendBtn.setDisable(true);
                        activateBtn.setDisable(false);
                    } else {
                        suspendBtn.setDisable(false);
                        activateBtn.setDisable(true);
                    }
                    setGraphic(actionBox);
                }
            }
        });

        userTable.getColumns().addAll(idCol, nameCol, emailCol, statusCol, dateCol, actionCol);
        loadCustomers(userTable);

        HBox buttonBar = new HBox(10);
        Button addBtn = new Button("Add New Customer");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand;");
        addBtn.setOnAction(e -> showAddCustomerDialog(userTable));

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadCustomers(userTable));

        buttonBar.getChildren().addAll(addBtn, refreshBtn);

        container.getChildren().addAll(title, userTable, buttonBar);
        return container;
    }

    private void showAddCustomerDialog(TableView<Customer> table) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add New Customer");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Enter customer name");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter email address");
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Customer", "Premium Customer", "VIP");
        roleBox.setValue("Customer");

        grid.add(new Label("Customer Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Role:"), 0, 2);
        grid.add(roleBox, 1, 2);

        Button saveBtn = new Button("Save");
        saveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, saveBtn, cancelBtn);
        grid.add(buttons, 1, 3);

        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String role = roleBox.getValue();

            if (name.isEmpty() || email.isEmpty()) {
                showError("Please fill in all fields!");
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showError("Please enter a valid email address!");
                return;
            }

            try {
                Connection conn = DataConnection.getConnection();

                // Check if email already exists
                PreparedStatement checkStmt = conn.prepareStatement(
                        "SELECT COUNT(*) FROM Customer WHERE email = ?"
                );
                checkStmt.setString(1, email);
                ResultSet checkRs = checkStmt.executeQuery();
                checkRs.next();
                if (checkRs.getInt(1) > 0) {
                    checkRs.close();
                    checkStmt.close();
                    showError("A customer with this email already exists!");
                    return;
                }
                checkRs.close();
                checkStmt.close();

                // Insert new customer
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO Customer (customer_name, email, role, account_status) " +
                                "VALUES (?, ?, ?, 'Active')",
                        new String[]{"customer_id"}
                );
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, role);
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                int customerId = -1;
                if (rs.next()) {
                    customerId = rs.getInt(1);
                }
                rs.close();
                stmt.close();

                // Log action
                PreparedStatement logStmt = conn.prepareStatement(
                        "INSERT INTO AdminUserManagement (admin_id, customer_id, action_type, notes) " +
                                "VALUES (?, ?, ?, ?)"
                );
                logStmt.setInt(1, adminId);
                logStmt.setInt(2, customerId);
                logStmt.setString(3, "add");
                logStmt.setString(4, "Added new customer: " + name + " (" + email + ")");
                logStmt.executeUpdate();
                logStmt.close();

                showSuccess("Customer added successfully!");
                loadCustomers(table);
                dialog.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                showError("Failed to add customer: " + ex.getMessage());
            }
        });

        cancelBtn.setOnAction(e -> dialog.close());

        Scene scene = new Scene(grid, 400, 200);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void loadCustomers(TableView<Customer> table) {
        ObservableList<Customer> customers = FXCollections.observableArrayList();
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT customer_id, customer_name, email, account_status, creation_date FROM Customer"
            );
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("email"),
                        rs.getString("account_status"),
                        rs.getDate("creation_date").toString()
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        table.setItems(customers);
    }

    private void performUserAction(Customer customer, String newStatus, String actionType) {
        try {
            Connection conn = DataConnection.getConnection();

            // Update customer status
            PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE Customer SET account_status = ? WHERE customer_id = ?"
            );
            updateStmt.setString(1, newStatus);
            updateStmt.setInt(2, customer.getId());
            updateStmt.executeUpdate();
            updateStmt.close();

            // Log action
            PreparedStatement logStmt = conn.prepareStatement(
                    "INSERT INTO AdminUserManagement (admin_id, customer_id, action_type, notes) " +
                            "VALUES (?, ?, ?, ?)"
            );
            logStmt.setInt(1, adminId);
            logStmt.setInt(2, customer.getId());
            logStmt.setString(3, actionType);
            logStmt.setString(4, "Changed status to " + newStatus);
            logStmt.executeUpdate();
            logStmt.close();

            showSuccess("User " + actionType + "d successfully!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Failed to update user status: " + ex.getMessage());
        }
    }

    // ==================== MOVIE MANAGEMENT ====================
    private VBox createMovieManagementTab() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        Label title = new Label("Movie Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Movie> movieTable = new TableView<>();
        movieTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Movie, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getId()).asObject());

        TableColumn<Movie, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getTitle()));

        TableColumn<Movie, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getReleaseYear()).asObject());

        TableColumn<Movie, String> langCol = new TableColumn<>("Language");
        langCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getLanguage()));

        TableColumn<Movie, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(
                data.getValue().getPrice()).asObject());
        priceCol.setCellFactory(col -> new TableCell<Movie, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("$%.2f", price));
            }
        });

        TableColumn<Movie, String> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().isAvailable() ? "Yes" : "No"));

        TableColumn<Movie, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<Movie, Void>() {
            private final Button editBtn = new Button("Edit");
            private final Button toggleBtn = new Button("Toggle");
            private final Button deleteBtn = new Button("Delete");
            private final HBox actionBox = new HBox(5, editBtn, toggleBtn, deleteBtn);

            {
                editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-cursor: hand;");
                toggleBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");

                editBtn.setOnAction(e -> {
                    Movie movie = getTableView().getItems().get(getIndex());
                    showEditMovieDialog(movie, movieTable);
                });

                toggleBtn.setOnAction(e -> {
                    Movie movie = getTableView().getItems().get(getIndex());
                    toggleMovieAvailability(movie, movieTable);
                });

                deleteBtn.setOnAction(e -> {
                    Movie movie = getTableView().getItems().get(getIndex());
                    deleteMovie(movie, movieTable);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionBox);
            }
        });

        movieTable.getColumns().addAll(idCol, titleCol, yearCol, langCol, priceCol, availCol, actionCol);
        loadMovies(movieTable);

        HBox buttonBar = new HBox(10);
        Button addBtn = new Button("Add New Movie");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand;");
        addBtn.setOnAction(e -> showAddMovieDialog(movieTable));

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadMovies(movieTable));

        buttonBar.getChildren().addAll(addBtn, refreshBtn);

        container.getChildren().addAll(title, movieTable, buttonBar);
        return container;
    }

    private void loadMovies(TableView<Movie> table) {
        ObservableList<Movie> movies = FXCollections.observableArrayList();
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT movie_id, title, release_year, language, price, is_available FROM Movie"
            );
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                movies.add(new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getInt("release_year"),
                        rs.getString("language"),
                        rs.getDouble("price"),
                        "Y".equals(rs.getString("is_available"))
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        table.setItems(movies);
    }

    private void showAddMovieDialog(TableView<Movie> table) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add New Movie");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField titleField = new TextField();
        TextField yearField = new TextField();
        TextField langField = new TextField();
        TextField priceField = new TextField();

        // ListViews for multi-selection
        ListView<String> genreList = new ListView<>();
        genreList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        genreList.setPrefHeight(100);

        ListView<String> actorList = new ListView<>();
        actorList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        actorList.setPrefHeight(100);

        ListView<String> directorList = new ListView<>();
        directorList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        directorList.setPrefHeight(100);

        try (Connection conn = DataConnection.getConnection()) {
            // Load genres
            PreparedStatement gStmt = conn.prepareStatement("SELECT genre_name FROM Genre");
            ResultSet gRs = gStmt.executeQuery();
            while (gRs.next()) genreList.getItems().add(gRs.getString("genre_name"));
            gRs.close();
            gStmt.close();

            // Load actors
            PreparedStatement aStmt = conn.prepareStatement("SELECT actor_name FROM Actor");
            ResultSet aRs = aStmt.executeQuery();
            while (aRs.next()) actorList.getItems().add(aRs.getString("actor_name"));
            aRs.close();
            aStmt.close();

            // Load directors
            PreparedStatement dStmt = conn.prepareStatement("SELECT director_name FROM Director");
            ResultSet dRs = dStmt.executeQuery();
            while (dRs.next()) directorList.getItems().add(dRs.getString("director_name"));
            dRs.close();
            dStmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        // Layout
        grid.add(new Label("Title:"), 0, 0);        grid.add(titleField, 1, 0);
        grid.add(new Label("Release Year:"), 0, 1); grid.add(yearField, 1, 1);
        grid.add(new Label("Language:"), 0, 2);    grid.add(langField, 1, 2);
        grid.add(new Label("Price:"), 0, 3);       grid.add(priceField, 1, 3);
        grid.add(new Label("Genres:"), 0, 4);      grid.add(genreList, 1, 4);
        grid.add(new Label("Actors:"), 0, 5);      grid.add(actorList, 1, 5);
        grid.add(new Label("Directors:"), 0, 6);   grid.add(directorList, 1, 6);

        Button saveBtn = new Button("Save");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, saveBtn, cancelBtn);
        grid.add(buttons, 1, 7);

        saveBtn.setOnAction(e -> {
            try {
                String title = titleField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());
                String lang = langField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());

                if (title.isEmpty() || lang.isEmpty()) {
                    showError("Title and Language cannot be empty!");
                    return;
                }

                Connection conn = DataConnection.getConnection();
                // Insert movie
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO Movie (title, release_year, language, price, is_available) VALUES (?, ?, ?, ?, 'Y')",
                        new String[]{"movie_id"});
                stmt.setString(1, title);
                stmt.setInt(2, year);
                stmt.setString(3, lang);
                stmt.setDouble(4, price);
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                int movieId = -1;
                if (rs.next()) movieId = rs.getInt(1);
                rs.close();
                stmt.close();

                // Insert genres
                for (String g : genreList.getSelectionModel().getSelectedItems()) {
                    PreparedStatement gStmt = conn.prepareStatement(
                            "INSERT INTO Movie_Genre(movie_id, genre_id) VALUES (?, (SELECT genre_id FROM Genre WHERE genre_name = ?))"
                    );
                    gStmt.setInt(1, movieId);
                    gStmt.setString(2, g);
                    gStmt.executeUpdate();
                    gStmt.close();
                }

                // Insert actors
                for (String a : actorList.getSelectionModel().getSelectedItems()) {
                    PreparedStatement aStmt = conn.prepareStatement(
                            "INSERT INTO Movie_Actors(movie_id, actor_id) VALUES (?, (SELECT actor_id FROM Actor WHERE actor_name = ?))"
                    );
                    aStmt.setInt(1, movieId);
                    aStmt.setString(2, a);
                    aStmt.executeUpdate();
                    aStmt.close();
                }

                // Insert directors
                for (String d : directorList.getSelectionModel().getSelectedItems()) {
                    PreparedStatement dStmt = conn.prepareStatement(
                            "INSERT INTO Movie_Director(movie_id, director_id) VALUES (?, (SELECT director_id FROM Director WHERE director_name = ?))"
                    );
                    dStmt.setInt(1, movieId);
                    dStmt.setString(2, d);
                    dStmt.executeUpdate();
                    dStmt.close();
                }

                logMovieAction(movieId, "add", "Added new movie: " + title);
                showSuccess("Movie added successfully!");
                loadMovies(table);
                dialog.close();

            } catch (Exception ex) {
                ex.printStackTrace();
                showError("Failed to add movie: " + ex.getMessage());
            }
        });

        cancelBtn.setOnAction(ev -> dialog.close());

        Scene scene = new Scene(grid, 500, 600);
        dialog.setScene(scene);
        dialog.showAndWait();
    }


    private void showEditMovieDialog(Movie movie, TableView<Movie> table) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Movie");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField titleField = new TextField(movie.getTitle());
        TextField yearField = new TextField(String.valueOf(movie.getReleaseYear()));
        TextField langField = new TextField(movie.getLanguage());
        TextField priceField = new TextField(String.valueOf(movie.getPrice()));

        // ListViews for multi-selection
        ListView<String> genreList = new ListView<>();
        genreList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        genreList.setPrefHeight(100);

        ListView<String> actorList = new ListView<>();
        actorList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        actorList.setPrefHeight(100);

        ListView<String> directorList = new ListView<>();
        directorList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        directorList.setPrefHeight(100);

        try (Connection conn = DataConnection.getConnection()) {
            // Load genres
            PreparedStatement gStmt = conn.prepareStatement("SELECT genre_name FROM Genre");
            ResultSet gRs = gStmt.executeQuery();
            while (gRs.next()) genreList.getItems().add(gRs.getString("genre_name"));
            gRs.close();
            gStmt.close();

            // Pre-select existing genres
            PreparedStatement pgStmt = conn.prepareStatement(
                    "SELECT g.genre_name FROM Genre g " +
                            "JOIN Movie_Genre mg ON g.genre_id = mg.genre_id " +
                            "WHERE mg.movie_id = ?");
            pgStmt.setInt(1, movie.getId());
            ResultSet pgRs = pgStmt.executeQuery();
            while (pgRs.next()) genreList.getSelectionModel().select(pgRs.getString("genre_name"));
            pgRs.close();
            pgStmt.close();

            // Load actors
            PreparedStatement aStmt = conn.prepareStatement("SELECT actor_name FROM Actor");
            ResultSet aRs = aStmt.executeQuery();
            while (aRs.next()) actorList.getItems().add(aRs.getString("actor_name"));
            aRs.close();
            aStmt.close();

            // Pre-select existing actors
            PreparedStatement paStmt = conn.prepareStatement(
                    "SELECT a.actor_name FROM Actor a " +
                            "JOIN Movie_Actors ma ON a.actor_id = ma.actor_id " +
                            "WHERE ma.movie_id = ?");
            paStmt.setInt(1, movie.getId());
            ResultSet paRs = paStmt.executeQuery();
            while (paRs.next()) actorList.getSelectionModel().select(paRs.getString("actor_name"));
            paRs.close();
            paStmt.close();

            // Load directors
            PreparedStatement dStmt = conn.prepareStatement("SELECT director_name FROM Director");
            ResultSet dRs = dStmt.executeQuery();
            while (dRs.next()) directorList.getItems().add(dRs.getString("director_name"));
            dRs.close();
            dStmt.close();

            // Pre-select existing directors
            PreparedStatement pdStmt = conn.prepareStatement(
                    "SELECT d.director_name FROM Director d " +
                            "JOIN Movie_Director md ON d.director_id = md.director_id " +
                            "WHERE md.movie_id = ?");
            pdStmt.setInt(1, movie.getId());
            ResultSet pdRs = pdStmt.executeQuery();
            while (pdRs.next()) directorList.getSelectionModel().select(pdRs.getString("director_name"));
            pdRs.close();
            pdStmt.close();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        // Layout
        grid.add(new Label("Title:"), 0, 0);        grid.add(titleField, 1, 0);
        grid.add(new Label("Release Year:"), 0, 1); grid.add(yearField, 1, 1);
        grid.add(new Label("Language:"), 0, 2);    grid.add(langField, 1, 2);
        grid.add(new Label("Price:"), 0, 3);       grid.add(priceField, 1, 3);
        grid.add(new Label("Genres:"), 0, 4);      grid.add(genreList, 1, 4);
        grid.add(new Label("Actors:"), 0, 5);      grid.add(actorList, 1, 5);
        grid.add(new Label("Directors:"), 0, 6);   grid.add(directorList, 1, 6);

        Button saveBtn = new Button("Save");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, saveBtn, cancelBtn);
        grid.add(buttons, 1, 7);

        saveBtn.setOnAction(e -> {
            try {
                String title = titleField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());
                String lang = langField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());

                if (title.isEmpty() || lang.isEmpty()) {
                    showError("Title and Language cannot be empty!");
                    return;
                }

                Connection conn = DataConnection.getConnection();

                // Update movie details
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE Movie SET title = ?, release_year = ?, language = ?, price = ? WHERE movie_id = ?");
                stmt.setString(1, title);
                stmt.setInt(2, year);
                stmt.setString(3, lang);
                stmt.setDouble(4, price);
                stmt.setInt(5, movie.getId());
                stmt.executeUpdate();
                stmt.close();

                // Update genres
                PreparedStatement delGenres = conn.prepareStatement("DELETE FROM Movie_Genre WHERE movie_id = ?");
                delGenres.setInt(1, movie.getId());
                delGenres.executeUpdate();
                delGenres.close();
                for (String g : genreList.getSelectionModel().getSelectedItems()) {
                    PreparedStatement gStmt = conn.prepareStatement(
                            "INSERT INTO Movie_Genre(movie_id, genre_id) VALUES (?, (SELECT genre_id FROM Genre WHERE genre_name = ?))"
                    );
                    gStmt.setInt(1, movie.getId());
                    gStmt.setString(2, g);
                    gStmt.executeUpdate();
                    gStmt.close();
                }

                // Update actors
                PreparedStatement delActors = conn.prepareStatement("DELETE FROM Movie_Actors WHERE movie_id = ?");
                delActors.setInt(1, movie.getId());
                delActors.executeUpdate();
                delActors.close();
                for (String a : actorList.getSelectionModel().getSelectedItems()) {
                    PreparedStatement aStmt = conn.prepareStatement(
                            "INSERT INTO Movie_Actors(movie_id, actor_id) VALUES (?, (SELECT actor_id FROM Actor WHERE actor_name = ?))"
                    );
                    aStmt.setInt(1, movie.getId());
                    aStmt.setString(2, a);
                    aStmt.executeUpdate();
                    aStmt.close();
                }

                // Update directors
                PreparedStatement delDirectors = conn.prepareStatement("DELETE FROM Movie_Director WHERE movie_id = ?");
                delDirectors.setInt(1, movie.getId());
                delDirectors.executeUpdate();
                delDirectors.close();
                for (String d : directorList.getSelectionModel().getSelectedItems()) {
                    PreparedStatement dStmt = conn.prepareStatement(
                            "INSERT INTO Movie_Director(movie_id, director_id) VALUES (?, (SELECT director_id FROM Director WHERE director_name = ?))"
                    );
                    dStmt.setInt(1, movie.getId());
                    dStmt.setString(2, d);
                    dStmt.executeUpdate();
                    dStmt.close();
                }

                logMovieAction(movie.getId(), "update", "Updated movie: " + title);
                showSuccess("Movie updated successfully!");
                loadMovies(table);
                dialog.close();

            } catch (Exception ex) {
                ex.printStackTrace();
                showError("Failed to update movie: " + ex.getMessage());
            }
        });

        cancelBtn.setOnAction(ev -> dialog.close());

        Scene scene = new Scene(grid, 500, 600);
        dialog.setScene(scene);
        dialog.showAndWait();
    }



    private void toggleMovieAvailability(Movie movie, TableView<Movie> table) {
        try {
            String newStatus = movie.isAvailable() ? "N" : "Y";
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE Movie SET is_available = ? WHERE movie_id = ?"
            );
            stmt.setString(1, newStatus);
            stmt.setInt(2, movie.getId());
            stmt.executeUpdate();
            stmt.close();

            logMovieAction(movie.getId(), "toggle_availability",
                    "Changed availability to " + ("Y".equals(newStatus) ? "Available" : "Unavailable"));

            showSuccess("Movie availability updated!");
            loadMovies(table);
        } catch (SQLException ex) {
            showError("Failed to update movie: " + ex.getMessage());
        }
    }

    private void deleteMovie(Movie movie, TableView<Movie> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Movie");
        confirm.setHeaderText("Delete " + movie.getTitle() + "?");
        confirm.setContentText("This action cannot be undone!");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DataConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(
                            "DELETE FROM Movie WHERE movie_id = ?"
                    );
                    stmt.setInt(1, movie.getId());
                    stmt.executeUpdate();
                    stmt.close();

                    logMovieAction(movie.getId(), "delete", "Deleted movie: " + movie.getTitle());

                    showSuccess("Movie deleted successfully!");
                    loadMovies(table);
                } catch (SQLException ex) {
                    showError("Failed to delete movie: " + ex.getMessage());
                }
            }
        });
    }

    private void logMovieAction(int movieId, String actionType, String notes) {
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO AdminMovieActions (admin_id, movie_id, action_type, notes) " +
                            "VALUES (?, ?, ?, ?)"
            );
            stmt.setInt(1, adminId);
            stmt.setInt(2, movieId);
            stmt.setString(3, actionType);
            stmt.setString(4, notes);
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ==================== ORDER MANAGEMENT ====================
    private VBox createOrderManagementTab() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        Label title = new Label("Order Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<OrderInfo> orderTable = new TableView<>();
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<OrderInfo, Integer> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().orderId).asObject());

        TableColumn<OrderInfo, Integer> custCol = new TableColumn<>("Customer ID");
        custCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().customerId).asObject());

        TableColumn<OrderInfo, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().orderDate));

        TableColumn<OrderInfo, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().orderType));

        TableColumn<OrderInfo, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().orderStatus));

        TableColumn<OrderInfo, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(
                data.getValue().totalAmount).asObject());
        amountCol.setCellFactory(col -> new TableCell<OrderInfo, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("$%.2f", amount));
            }
        });

        TableColumn<OrderInfo, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<OrderInfo, Void>() {
            private final Button cancelBtn = new Button("Cancel");
            private final Button refundBtn = new Button("Refund");
            private final HBox actionBox = new HBox(5, cancelBtn, refundBtn);

            {
                cancelBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");
                refundBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-cursor: hand;");

                cancelBtn.setOnAction(e -> {
                    OrderInfo order = getTableView().getItems().get(getIndex());
                    performOrderAction(order, "Cancelled", "cancel", orderTable);
                });

                refundBtn.setOnAction(e -> {
                    OrderInfo order = getTableView().getItems().get(getIndex());
                    performOrderAction(order, "Refunded", "refund", orderTable);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    OrderInfo order = getTableView().getItems().get(getIndex());
                    boolean isCompleted = "Completed".equals(order.orderStatus);
                    cancelBtn.setDisable(!isCompleted);
                    refundBtn.setDisable(!isCompleted);
                    setGraphic(actionBox);
                }
            }
        });

        orderTable.getColumns().addAll(idCol, custCol, dateCol, typeCol, statusCol, amountCol, actionCol);
        loadOrders(orderTable);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadOrders(orderTable));

        container.getChildren().addAll(title, orderTable, refreshBtn);
        return container;
    }

    private void loadOrders(TableView<OrderInfo> table) {
        ObservableList<OrderInfo> orders = FXCollections.observableArrayList();
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT order_id, customer_id, order_date, order_type, order_status, total_amount " +
                            "FROM Orders ORDER BY order_date DESC"
            );
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orders.add(new OrderInfo(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getDate("order_date").toString(),
                        rs.getString("order_type"),
                        rs.getString("order_status"),
                        rs.getDouble("total_amount")
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        table.setItems(orders);
    }

    private void performOrderAction(OrderInfo order, String newStatus, String actionType,
                                    TableView<OrderInfo> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Action");
        confirm.setHeaderText(actionType.substring(0, 1).toUpperCase() + actionType.substring(1) +
                " Order #" + order.orderId + "?");
        confirm.setContentText("This will change the order status to " + newStatus);

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DataConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE Orders SET order_status = ? WHERE order_id = ?"
                    );
                    stmt.setString(1, newStatus);
                    stmt.setInt(2, order.orderId);
                    stmt.executeUpdate();
                    stmt.close();

                    // Log action
                    PreparedStatement logStmt = conn.prepareStatement(
                            "INSERT INTO AdminOrderActions (admin_id, order_id, action_type, notes) " +
                                    "VALUES (?, ?, ?, ?)"
                    );
                    logStmt.setInt(1, adminId);
                    logStmt.setInt(2, order.orderId);
                    logStmt.setString(3, actionType);
                    logStmt.setString(4, "Changed order status to " + newStatus);
                    logStmt.executeUpdate();
                    logStmt.close();

                    showSuccess("Order " + actionType + "ed successfully!");
                    loadOrders(table);
                } catch (SQLException ex) {
                    showError("Failed to update order: " + ex.getMessage());
                }
            }
        });
    }

    // ==================== REVIEW MANAGEMENT ====================
    private VBox createReviewManagementTab() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        Label title = new Label("Review Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<ReviewInfo> reviewTable = new TableView<>();
        reviewTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ReviewInfo, Integer> idCol = new TableColumn<>("Review ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().reviewId).asObject());

        TableColumn<ReviewInfo, Integer> custCol = new TableColumn<>("Customer ID");
        custCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().customerId).asObject());

        TableColumn<ReviewInfo, Integer> movieCol = new TableColumn<>("Movie ID");
        movieCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().movieId).asObject());

        TableColumn<ReviewInfo, Integer> ratingCol = new TableColumn<>("Rating");
        ratingCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().rating).asObject());

        TableColumn<ReviewInfo, String> textCol = new TableColumn<>("Review");
        textCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().reviewText));

        TableColumn<ReviewInfo, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().moderationStatus));

        TableColumn<ReviewInfo, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<ReviewInfo, Void>() {
            private final Button approveBtn = new Button("Approve");
            private final Button flagBtn = new Button("Flag");
            private final Button removeBtn = new Button("Remove");
            private final HBox actionBox = new HBox(5, approveBtn, flagBtn, removeBtn);

            {
                approveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand;");
                flagBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-cursor: hand;");
                removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");

                approveBtn.setOnAction(e -> {
                    ReviewInfo review = getTableView().getItems().get(getIndex());
                    performReviewAction(review, "Approved", "approve", reviewTable);
                });

                flagBtn.setOnAction(e -> {
                    ReviewInfo review = getTableView().getItems().get(getIndex());
                    performReviewAction(review, "Flagged", "flag", reviewTable);
                });

                removeBtn.setOnAction(e -> {
                    ReviewInfo review = getTableView().getItems().get(getIndex());
                    performReviewAction(review, "Removed", "remove", reviewTable);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    ReviewInfo review = getTableView().getItems().get(getIndex());
                    approveBtn.setDisable("Approved".equals(review.moderationStatus));
                    flagBtn.setDisable("Flagged".equals(review.moderationStatus) ||
                            "Removed".equals(review.moderationStatus));
                    removeBtn.setDisable("Removed".equals(review.moderationStatus));
                    setGraphic(actionBox);
                }
            }
        });

        reviewTable.getColumns().addAll(idCol, custCol, movieCol, ratingCol, textCol, statusCol, actionCol);
        loadReviews(reviewTable);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadReviews(reviewTable));

        container.getChildren().addAll(title, reviewTable, refreshBtn);
        return container;
    }

    private void loadReviews(TableView<ReviewInfo> table) {
        ObservableList<ReviewInfo> reviews = FXCollections.observableArrayList();
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT review_id, customer_id, movie_id, rating, review_text, moderation_status " +
                            "FROM Review ORDER BY review_date DESC"
            );
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reviews.add(new ReviewInfo(
                        rs.getInt("review_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("movie_id"),
                        rs.getInt("rating"),
                        rs.getString("review_text"),
                        rs.getString("moderation_status")
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        table.setItems(reviews);
    }

    private void performReviewAction(ReviewInfo review, String newStatus, String actionType,
                                     TableView<ReviewInfo> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Action");
        confirm.setHeaderText(actionType.substring(0, 1).toUpperCase() + actionType.substring(1) +
                " Review #" + review.reviewId + "?");
        confirm.setContentText("This will change the review status to " + newStatus);

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DataConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE Review SET moderation_status = ? WHERE review_id = ?"
                    );
                    stmt.setString(1, newStatus);
                    stmt.setInt(2, review.reviewId);
                    stmt.executeUpdate();
                    stmt.close();

                    // Log action
                    PreparedStatement logStmt = conn.prepareStatement(
                            "INSERT INTO AdminReviewActions (admin_id, review_id, action_type, notes) " +
                                    "VALUES (?, ?, ?, ?)"
                    );
                    logStmt.setInt(1, adminId);
                    logStmt.setInt(2, review.reviewId);
                    logStmt.setString(3, actionType);
                    logStmt.setString(4, "Changed review status to " + newStatus);
                    logStmt.executeUpdate();
                    logStmt.close();

                    showSuccess("Review " + actionType + "d successfully!");
                    loadReviews(table);
                } catch (SQLException ex) {
                    showError("Failed to update review: " + ex.getMessage());
                }
            }
        });
    }

    // ==================== ACTIVITY LOGS ====================
    private VBox createActivityLogsTab() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        Label title = new Label("Admin Activity Logs");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TabPane logTabs = new TabPane();
        logTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab userLogTab = new Tab("User Actions");
        userLogTab.setContent(createLogTable("AdminUserManagement"));

        Tab movieLogTab = new Tab("Movie Actions");
        movieLogTab.setContent(createLogTable("AdminMovieActions"));

        Tab orderLogTab = new Tab("Order Actions");
        orderLogTab.setContent(createLogTable("AdminOrderActions"));

        Tab reviewLogTab = new Tab("Review Actions");
        reviewLogTab.setContent(createLogTable("AdminReviewActions"));

        logTabs.getTabs().addAll(userLogTab, movieLogTab, orderLogTab, reviewLogTab);

        container.getChildren().addAll(title, logTabs);
        return container;
    }

    private VBox createLogTable(String tableName) {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        TableView<ObservableList<String>> tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        try {
            Connection conn = DataConnection.getConnection();
            String sql = "SELECT * FROM " + tableName + " ORDER BY action_timestamp DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            int columnCount = rs.getMetaData().getColumnCount();

            // Setup Table Columns
            for (int i = 1; i <= columnCount; i++) {
                final int colIndex = i;
                String columnName = rs.getMetaData().getColumnName(i);
                TableColumn<ObservableList<String>, String> column = new TableColumn<>(columnName);
                column.setCellValueFactory(data -> {
                    ObservableList<String> rowValues = data.getValue();
                    return new javafx.beans.property.SimpleStringProperty(rowValues.get(colIndex - 1));
                });
                tableView.getColumns().add(column);
            }

            // Add data to TableView
            ObservableList<ObservableList<String>> data = FXCollections.observableArrayList();
            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    row.add(value != null ? value : "");
                }
                data.add(row);
            }
            tableView.setItems(data);

            rs.close();
            stmt.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        container.getChildren().add(tableView);
        return container;
    }

    // ==================== HELPER METHODS ====================
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Operation Failed");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void logout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.setContentText("You will be returned to the login screen.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                stage.close();
            }
        });
    }

    // ==================== HELPER CLASSES ====================
    static class Customer {
        private int id;
        private String name;
        private String email;
        private String status;
        private String creationDate;

        public Customer(int id, String name, String email, String status, String creationDate) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.status = status;
            this.creationDate = creationDate;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getStatus() { return status; }
        public String getCreationDate() { return creationDate; }
    }

    static class OrderInfo {
        int orderId;
        int customerId;
        String orderDate;
        String orderType;
        String orderStatus;
        double totalAmount;

        public OrderInfo(int orderId, int customerId, String orderDate, String orderType,
                         String orderStatus, double totalAmount) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.orderDate = orderDate;
            this.orderType = orderType;
            this.orderStatus = orderStatus;
            this.totalAmount = totalAmount;
        }
    }

    static class ReviewInfo {
        int reviewId;
        int customerId;
        int movieId;
        int rating;
        String reviewText;
        String moderationStatus;

        public ReviewInfo(int reviewId, int customerId, int movieId, int rating,
                          String reviewText, String moderationStatus) {
            this.reviewId = reviewId;
            this.customerId = customerId;
            this.movieId = movieId;
            this.rating = rating;
            this.reviewText = reviewText;
            this.moderationStatus = moderationStatus;
        }
    }
}