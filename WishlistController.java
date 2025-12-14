package com.example.demo4;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

// ==================== WISHLIST CONTROLLER ====================
public class WishlistController {
    private Stage parentStage;
    private int customerId;
    private String customerEmail;

    public WishlistController(Stage parentStage, int customerId, String customerEmail) {
        this.parentStage = parentStage;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
    }


    public void show() {
        Stage wishlistStage = new Stage();
        wishlistStage.initModality(Modality.APPLICATION_MODAL);
        wishlistStage.initOwner(parentStage);
        wishlistStage.setTitle("My Wishlists");

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Header
        HBox header = createHeader();

        // Wishlist Table
        TableView<Wishlist> wishlistTable = new TableView<>();
        wishlistTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Wishlist, String> nameCol = new TableColumn<>("Wishlist Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getName()));

        TableColumn<Wishlist, Integer> countCol = new TableColumn<>("Movies");
        countCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getMovieCount()).asObject());

        TableColumn<Wishlist, String> privacyCol = new TableColumn<>("Privacy");
        privacyCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getIsPublic()));

        TableColumn<Wishlist, String> dateCol = new TableColumn<>("Created");
        dateCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getCreatedDate()));

        TableColumn<Wishlist, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<Wishlist, Void>() {
            private final Button viewBtn = new Button("View");
            private final Button deleteBtn = new Button("Delete");
            private final HBox actionBox = new HBox(5, viewBtn, deleteBtn);

            {
                viewBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");

                viewBtn.setOnAction(e -> {
                    Wishlist wishlist = getTableView().getItems().get(getIndex());
                    showWishlistDetails(wishlist, wishlistTable);
                });

                deleteBtn.setOnAction(e -> {
                    Wishlist wishlist = getTableView().getItems().get(getIndex());
                    deleteWishlist(wishlist, wishlistTable);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionBox);
            }
        });

        wishlistTable.getColumns().addAll(nameCol, countCol, privacyCol, dateCol, actionCol);
        loadWishlists(wishlistTable);

        // Action Buttons
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        Button createBtn = new Button("Create New Wishlist");
        createBtn.setStyle(
                "-fx-background-color: #4CAF50; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 10 20 10 20; " +
                        "-fx-font-size: 14px; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        createBtn.setOnAction(e -> showCreateWishlistDialog(wishlistTable));

        Button closeBtn = new Button("Close");
        closeBtn.setStyle(
                "-fx-background-color: #757575; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 10 20 10 20; " +
                        "-fx-font-size: 14px; " +
                        "-fx-background-radius: 3; " +
                        "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> wishlistStage.close());

        buttonBar.getChildren().addAll(createBtn, closeBtn);

        root.getChildren().addAll(header, wishlistTable, buttonBar);

        Scene scene = new Scene(root, 800, 500);
        wishlistStage.setScene(scene);
        wishlistStage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setPadding(new Insets(10));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #9C27B0; -fx-background-radius: 5;");

        Label title = new Label("💜 My Wishlists");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        header.getChildren().add(title);
        return header;
    }

    private void loadWishlists(TableView<Wishlist> table) {
        table.setItems(WishlistManager.getInstance().getCustomerWishlists(customerId));
    }

    private void showCreateWishlistDialog(TableView<Wishlist> table) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Create New Wishlist");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("e.g., My Favorites, Watch Later");

        CheckBox publicCheck = new CheckBox("Make this wishlist public");
        publicCheck.setSelected(true);

        grid.add(new Label("Wishlist Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(publicCheck, 1, 1);

        Button createBtn = new Button("Create");
        createBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button cancelBtn = new Button("Cancel");
        HBox buttons = new HBox(10, createBtn, cancelBtn);
        grid.add(buttons, 1, 2);

        createBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showError("Please enter a wishlist name!");
                return;
            }

            if (WishlistManager.getInstance().createWishlist(customerId, name, publicCheck.isSelected())) {
                showSuccess("Wishlist created successfully!");
                loadWishlists(table);
                dialog.close();
            } else {
                showError("Failed to create wishlist!");
            }
        });

        cancelBtn.setOnAction(e -> dialog.close());

        Scene scene = new Scene(grid, 400, 150);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showWishlistDetails(Wishlist wishlist, TableView<Wishlist> parentTable) {
        Stage detailStage = new Stage();
        detailStage.initModality(Modality.APPLICATION_MODAL);
        detailStage.setTitle(wishlist.getName());

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        Label title = new Label(wishlist.getName() + " (" + wishlist.getMovieCount() + " movies)");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TableView<WishlistMovie> movieTable = new TableView<>();
        movieTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<WishlistMovie, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getTitle()));

        TableColumn<WishlistMovie, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getReleaseYear()).asObject());

        TableColumn<WishlistMovie, String> langCol = new TableColumn<>("Language");
        langCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getLanguage()));

        TableColumn<WishlistMovie, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(
                data.getValue().getPrice()).asObject());
        priceCol.setCellFactory(col -> new TableCell<WishlistMovie, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("$%.2f", price));
            }
        });

        TableColumn<WishlistMovie, String> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getIsAvailable()));

        TableColumn<WishlistMovie, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<WishlistMovie, Void>() {
            private final Button addCartBtn = new Button("Add to Cart");
            private final Button removeBtn = new Button("Remove");
            private final HBox actionBox = new HBox(5, addCartBtn, removeBtn);

            {
                addCartBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-cursor: hand;");
                removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");

                addCartBtn.setOnAction(e -> {
                    WishlistMovie movie = getTableView().getItems().get(getIndex());
                    if (movie.isAvailable()) {
                        Movie m = new Movie(movie.getMovieId(), movie.getTitle(),
                                movie.getReleaseYear(), movie.getLanguage(),
                                movie.getPrice(), movie.isAvailable());
                        CartManager.getInstance().addMovie(m);
                        showSuccess(movie.getTitle() + " added to cart!");
                    } else {
                        showError("This movie is currently unavailable!");
                    }
                });

                removeBtn.setOnAction(e -> {
                    WishlistMovie movie = getTableView().getItems().get(getIndex());
                    if (WishlistManager.getInstance().removeMovieFromWishlist(
                            wishlist.getId(), movie.getMovieId())) {
                        showSuccess("Movie removed from wishlist!");
                        loadWishlistMovies(movieTable, wishlist.getId());
                        loadWishlists(parentTable);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    WishlistMovie movie = getTableView().getItems().get(getIndex());
                    addCartBtn.setDisable(!movie.isAvailable());
                    setGraphic(actionBox);
                }
            }
        });

        movieTable.getColumns().addAll(titleCol, yearCol, langCol, priceCol, availCol, actionCol);
        loadWishlistMovies(movieTable, wishlist.getId());

        Button closeBtn = new Button("Close");
        closeBtn.setOnAction(e -> detailStage.close());

        root.getChildren().addAll(title, movieTable, closeBtn);

        Scene scene = new Scene(root, 900, 500);
        detailStage.setScene(scene);
        detailStage.show();
    }

    private void loadWishlistMovies(TableView<WishlistMovie> table, int wishlistId) {
        table.setItems(WishlistManager.getInstance().getWishlistMovies(wishlistId));
    }

    private void deleteWishlist(Wishlist wishlist, TableView<Wishlist> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Wishlist");
        confirm.setHeaderText("Delete " + wishlist.getName() + "?");
        confirm.setContentText("This will permanently delete the wishlist and all movies in it.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (WishlistManager.getInstance().deleteWishlist(wishlist.getId())) {
                    showSuccess("Wishlist deleted successfully!");
                    loadWishlists(table);
                } else {
                    showError("Failed to delete wishlist!");
                }
            }
        });
    }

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
}