/**
 * This package contains classes for managing the shopping cart functionality
 * in the movie store application. It includes cart item management, 
 * cart operations, and the user interface for viewing and modifying the cart.
 */
package com.example.demo4;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

// ============ CartItem Class ============

/**
 * Represents an item in the shopping cart with movie details and quantity
 * This class serves as both a business object and a data model for TableView
 */
class CartItem {
    private Movie movie;    // The movie object associated with this cart item
    private int qty;        // Quantity of this movie in the cart

    /**
     * Constructor to create a new cart item
     *
     * @param movie The movie to add to cart
     * @param qty The quantity of the movie
     */
    public CartItem(Movie movie, int qty) {
        this.movie = movie;
        this.qty = qty;
    }

    // ============ Getter and Setter Methods ============

    /** @return The movie object */
    public Movie getMovie() { return movie; }

    /** @return The current quantity */
    public int getQty() { return qty; }

    /** @param qty New quantity to set */
    public void setQty(int qty) { this.qty = qty; }

    /**
     * Calculates total price for this cart item (price × quantity)
     * @return Total price for this item
     */
    public double getTotal() { return movie.getPrice() * qty; }

    // ============ TableView-Compatible Property Methods ============
    // These methods provide data in a format suitable for TableView columns

    /** @return Movie ID for table display */
    public int getMovieId() { return movie.getId(); }

    /** @return Movie title for table display */
    public String getTitle() { return movie.getTitle(); }

    /** @return Individual movie price for table display */
    public double getPrice() { return movie.getPrice(); }
}

// ============ CartManager Singleton ============

/**
 * Singleton class that manages the shopping cart operations
 * Provides centralized cart functionality across the application
 */
class CartManager {
    private static CartManager instance;            // Singleton instance
    private ObservableList<CartItem> items;        // Observable list for UI binding

    /**
     * Private constructor for singleton pattern
     * Initializes the observable items list
     */
    private CartManager() {
        items = FXCollections.observableArrayList();
    }

    /**
     * Gets the singleton instance of CartManager
     * Implements lazy initialization
     *
     * @return The single instance of CartManager
     */
    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    /**
     * Adds a movie to the cart or increments quantity if already present
     *
     * @param movie The movie to add to cart
     */
    public void addMovie(Movie movie) {
        // Check if movie already exists in cart
        for (CartItem item : items) {
            if (item.getMovie().getId() == movie.getId()) {
                item.setQty(item.getQty() + 1);  // Increment quantity
                return;
            }
        }
        // Add new cart item if movie not already in cart
        items.add(new CartItem(movie, 1));
    }

    /**
     * Removes a specific item from the cart
     *
     * @param item The cart item to remove
     */
    public void removeItem(CartItem item) { items.remove(item); }

    /**
     * Updates the quantity of a cart item
     * Removes the item if quantity becomes zero or negative
     *
     * @param item The cart item to update
     * @param newQty The new quantity value
     */
    public void updateQuantity(CartItem item, int newQty) {
        if (newQty <= 0) removeItem(item);
        else item.setQty(newQty);
    }

    /** Clears all items from the cart */
    public void clear() { items.clear(); }

    /**
     * Gets the observable list of cart items for UI binding
     *
     * @return Observable list of cart items
     */
    public ObservableList<CartItem> getItems() { return items; }

    /**
     * Calculates the total cost of all items in the cart
     *
     * @return Total cart value
     */
    public double getTotal() { return items.stream().mapToDouble(CartItem::getTotal).sum(); }

    /**
     * Gets the total number of items (sum of all quantities) in the cart
     *
     * @return Total item count
     */
    public int getItemCount() { return items.stream().mapToInt(CartItem::getQty).sum(); }
}

// ============ ViewCartController Class ============

/**
 * Controller class for the shopping cart view
 * Manages the UI and functionality for viewing and modifying cart contents,
 * including order options, quantity updates, and checkout process
 */
public class ViewCartController {
    // ============ Instance Variables ============
    private Stage parentStage;              // Reference to the parent stage
    private String customerEmail;          // Customer's email for identification
    private int customerId;                // Customer's ID from database
    private TableView<CartItem> cartTable; // Table displaying cart items
    private Label totalLabel;              // Label showing total amount
    private Label itemCountLabel;          // Label showing item count
    private ComboBox<String> orderTypeBox; // Dropdown for purchase/rental selection
    private ComboBox<String> paymentMethodBox; // Dropdown for payment method selection

    /**
     * Constructor to initialize the cart controller
     *
     * @param parentStage The parent stage for modal window management
     * @param customerEmail The email of the logged-in customer
     */
    public ViewCartController(Stage parentStage, String customerEmail) {
        this.parentStage = parentStage;
        this.customerEmail = customerEmail;
        this.customerId = getCustomerId(customerEmail); // Look up customer ID from email
    }

    /**
     * Retrieves customer ID from the database using email address
     *
     * @param email The customer's email address
     * @return Customer ID if found, -1 if not found or error occurs
     */
    private int getCustomerId(String email) {
        try {
            Connection conn = DataConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT customer_id FROM Customer WHERE email = ?"
            );
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("customer_id");
                rs.close();
                stmt.close();
                return id;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1; // Return -1 if customer not found or error occurred
    }

    /**
     * Displays the shopping cart window
     * Creates and shows a modal window with cart contents and controls
     */
    public void show() {
        Stage cartStage = new Stage();
        cartStage.initModality(Modality.APPLICATION_MODAL); // Make it modal
        cartStage.initOwner(parentStage);
        cartStage.setTitle("Shopping Cart");

        // Create UI components
        HBox header = createHeader();
        cartTable = createCartTable();
        VBox orderOptions = createOrderOptions();
        VBox summary = createSummary();
        HBox actions = createActionButtons(cartStage);

        // Arrange components in main layout
        VBox root = new VBox(15, header, cartTable, orderOptions, summary, actions);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        Scene scene = new Scene(root, 850, 650);
        cartStage.setScene(scene);
        cartStage.show();

        updateSummary(); // Initialize summary display
    }

    /**
     * Creates the header section with title and item count
     *
     * @return HBox containing the header components
     */
    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setPadding(new Insets(10));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #2196F3; -fx-background-radius: 5;");

        Label title = new Label("🛒 Your Shopping Cart");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS); // Push item count to the right

        itemCountLabel = new Label();
        itemCountLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");

        header.getChildren().addAll(title, spacer, itemCountLabel);
        return header;
    }

    /**
     * Creates the order options section with order type and payment method
     *
     * @return VBox containing order option controls
     */
    private VBox createOrderOptions() {
        VBox options = new VBox(10);
        options.setPadding(new Insets(15));
        options.setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #cccccc; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5;"
        );

        Label optionsTitle = new Label("Order Options");
        optionsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Order type selection (purchase/rental)
        HBox orderTypeRow = new HBox(10);
        orderTypeRow.setAlignment(Pos.CENTER_LEFT);
        Label orderTypeLabel = new Label("Order Type:");
        orderTypeLabel.setPrefWidth(120);
        orderTypeBox = new ComboBox<>();
        orderTypeBox.getItems().addAll("purchase", "rental");
        orderTypeBox.setValue("purchase"); // Default to purchase
        orderTypeBox.setPrefWidth(200);
        orderTypeBox.setOnAction(e -> refreshCartPrices()); // Update prices when changed
        orderTypeRow.getChildren().addAll(orderTypeLabel, orderTypeBox);

        // Payment method selection
        HBox paymentRow = new HBox(10);
        paymentRow.setAlignment(Pos.CENTER_LEFT);
        Label paymentLabel = new Label("Payment Method:");
        paymentLabel.setPrefWidth(120);
        paymentMethodBox = new ComboBox<>();
        paymentMethodBox.getItems().addAll("Credit Card", "Debit Card", "PayPal", "Apple Pay");
        paymentMethodBox.setValue("Credit Card"); // Default payment method
        paymentMethodBox.setPrefWidth(200);
        paymentRow.getChildren().addAll(paymentLabel, paymentMethodBox);

        options.getChildren().addAll(optionsTitle, orderTypeRow, paymentRow);
        return options;
    }

    /**
     * Creates the cart table with columns for movie details, quantity, and actions
     *
     * @return TableView configured for cart items
     */
    private TableView<CartItem> createCartTable() {
        TableView<CartItem> table = new TableView<>();
        table.setItems(CartManager.getInstance().getItems()); // Bind to cart data
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ============ Table Column Definitions ============

        // Movie ID column
        TableColumn<CartItem, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getMovieId()).asObject());
        idCol.setPrefWidth(50);

        // Movie title column
        TableColumn<CartItem, String> titleCol = new TableColumn<>("Movie Title");
        titleCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTitle()));
        titleCol.setPrefWidth(250);

        // Price column with dynamic pricing based on order type
        TableColumn<CartItem, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrice()).asObject());
        priceCol.setPrefWidth(80);
        priceCol.setCellFactory(col -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    // Apply rental discount if applicable
                    double adjusted = price * getOrderTypePriceMultiplier();
                    setText(String.format("$%.2f", adjusted));
                }
            }
        });

        // Quantity column with spinner for quantity adjustment
        TableColumn<CartItem, Integer> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getQty()).asObject());
        qtyCol.setPrefWidth(120);
        qtyCol.setCellFactory(col -> new TableCell<CartItem, Integer>() {
            private final Spinner<Integer> spinner = new Spinner<>(1, 10, 1);

            @Override
            protected void updateItem(Integer qty, boolean empty) {
                super.updateItem(qty, empty);
                if (empty) setGraphic(null);
                else {
                    CartItem item = getTableView().getItems().get(getIndex());
                    spinner.getValueFactory().setValue(item.getQty());
                    // Update cart when quantity changes
                    spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                        CartManager.getInstance().updateQuantity(item, newVal);
                        updateSummary();
                        getTableView().refresh();
                    });
                    setGraphic(spinner);
                }
            }
        });

        // Total column showing item total (price × quantity)
        TableColumn<CartItem, Double> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getTotal()).asObject());
        totalCol.setPrefWidth(100);
        totalCol.setCellFactory(col -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) setText(null);
                else {
                    CartItem item = getTableView().getItems().get(getIndex());
                    // Apply order type multiplier to total
                    double adjustedTotal = item.getMovie().getPrice() * item.getQty() * getOrderTypePriceMultiplier();
                    setText(String.format("$%.2f", adjustedTotal));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2196F3;");
                }
            }
        });

        // Action column with remove button
        TableColumn<CartItem, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(100);
        actionCol.setCellFactory(col -> new TableCell<CartItem, Void>() {
            private final Button removeBtn = new Button("Remove");
            {
                removeBtn.setStyle(
                        "-fx-background-color: #f44336; " +
                                "-fx-text-fill: white; " +
                                "-fx-padding: 5 10 5 10; " +
                                "-fx-background-radius: 3; " +
                                "-fx-cursor: hand;"
                );
                removeBtn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    CartManager.getInstance().removeItem(item);
                    updateSummary();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });

        // Add all columns to the table
        table.getColumns().addAll(idCol, titleCol, priceCol, qtyCol, totalCol, actionCol);
        return table;
    }

    /**
     * Creates the summary section showing the total amount
     *
     * @return VBox containing the total label
     */
    private VBox createSummary() {
        VBox summary = new VBox(10);
        summary.setPadding(new Insets(15));
        summary.setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #cccccc; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5;"
        );
        summary.setAlignment(Pos.CENTER_RIGHT); // Align total to right

        totalLabel = new Label();
        totalLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2196F3;");
        summary.getChildren().add(totalLabel);
        return summary;
    }

    /**
     * Creates the action buttons (Clear Cart, Continue Shopping, Checkout)
     *
     * @param cartStage The cart window stage for close operations
     * @return HBox containing the action buttons
     */
    private HBox createActionButtons(Stage cartStage) {
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(10));

        // Clear Cart button with confirmation dialog
        Button clearBtn = new Button("Clear Cart");
        clearBtn.setStyle("-fx-background-color: #757575; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-font-size: 14px; -fx-background-radius: 3; -fx-cursor: hand;");
        clearBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Clear Cart");
            confirm.setHeaderText("Are you sure?");
            confirm.setContentText("This will remove all items from your cart.");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    CartManager.getInstance().clear();
                    updateSummary();
                }
            });
        });

        // Continue Shopping button - closes cart window
        Button continueBtn = new Button("Continue Shopping");
        continueBtn.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-font-size: 14px; -fx-background-radius: 3; -fx-cursor: hand;");
        continueBtn.setOnAction(e -> cartStage.close());

        // Checkout button - proceeds to payment processing
        Button checkoutBtn = new Button("Proceed to Checkout");
        checkoutBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 3; -fx-cursor: hand;");
        checkoutBtn.setOnAction(e -> processCheckout(cartStage));

        actions.getChildren().addAll(clearBtn, continueBtn, checkoutBtn);
        return actions;
    }

    /**
     * Updates the summary information (item count and total)
     * Called whenever cart contents change
     */
    private void updateSummary() {
        CartManager cart = CartManager.getInstance();
        int itemCount = cart.getItemCount();
        // Calculate total with order type multiplier applied
        double total = cart.getItems().stream().mapToDouble(
                item -> item.getMovie().getPrice() * item.getQty() * getOrderTypePriceMultiplier()
        ).sum();

        itemCountLabel.setText(itemCount + " item(s)");
        totalLabel.setText(String.format("Total: $%.2f", total));
        cartTable.refresh(); // Refresh table to show updated prices
    }

    /**
     * Refreshes cart prices when order type changes
     * Triggers UI update to reflect price changes
     */
    private void refreshCartPrices() {
        updateSummary();
        cartTable.refresh();
    }

    /**
     * Gets the price multiplier based on selected order type
     * Rental orders get 50% discount
     *
     * @return 0.5 for rental, 1.0 for purchase
     */
    private double getOrderTypePriceMultiplier() {
        return "rental".equalsIgnoreCase(orderTypeBox.getValue()) ? 0.5 : 1.0;
    }

    /**
     * Processes the checkout operation
     * This method would typically handle payment processing and order confirmation
     *
     * @param cartStage The cart window stage
     */
    private void processCheckout(Stage cartStage) {
        CartManager cart = CartManager.getInstance();


        if (cart.getItems().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Empty Cart");
            alert.setHeaderText("Your cart is empty");
            alert.setContentText("Please add some movies before checking out.");
            alert.showAndWait();
            return;
        }


        if (customerId == -1) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Customer not found");
            alert.setContentText("Unable to process order. Please log in again.");
            alert.showAndWait();
            return;
        }


        // Confirmation Dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Purchase");
        confirm.setHeaderText("Complete your purchase?");
        confirm.setContentText(String.format(
                "Total items: %d\nTotal amount: $%.2f\nOrder Type: %s\nPayment Method: %s\n\nProceed with payment?",
                cart.getItemCount(),
                cart.getTotal(),
                orderTypeBox.getValue(),
                paymentMethodBox.getValue()
        ));


        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                processTransaction(cartStage);
            }
        });
    }


    private void processTransaction(Stage cartStage) {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement orderStmt = null;
        PreparedStatement orderDetailsStmt = null;
        PreparedStatement paymentStmt = null;
        PreparedStatement updateMovieStmt = null;
        ResultSet generatedKeys = null;


        try {
            conn = DataConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction


            // Step 1: Check if all movies are still available
            StringBuilder unavailableMovies = new StringBuilder();
            for (CartItem item : CartManager.getInstance().getItems()) {
                checkStmt = conn.prepareStatement(
                        "SELECT is_available FROM Movie WHERE movie_id = ?"
                );
                checkStmt.setInt(1, item.getMovie().getId());
                ResultSet rs = checkStmt.executeQuery();


                if (rs.next()) {
                    String available = rs.getString("is_available");
                    if (!"Y".equalsIgnoreCase(available)) {
                        unavailableMovies.append("- ").append(item.getTitle()).append("\n");
                    }
                } else {
                    unavailableMovies.append("- ").append(item.getTitle())
                            .append(" (Not found)\n");
                }
                rs.close();
                checkStmt.close();
            }


            // If any movie is unavailable, show error and rollback
            if (unavailableMovies.length() > 0) {
                conn.rollback();


                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Transaction Failed");
                alert.setHeaderText("Some movies are no longer available");
                alert.setContentText("The following movies are currently unavailable:\n\n" +
                        unavailableMovies.toString() +
                        "\nPlease remove them from your cart and try again.");
                alert.showAndWait();
                return;
            }


            // Step 2: Create Order
            String orderType = orderTypeBox.getValue();
            LocalDate rentalExpiration = null;
            if (orderType.equals("rental")) {
                rentalExpiration = LocalDate.now().plusDays(7); // 7-day rental
            }


            orderStmt = conn.prepareStatement(
                    "INSERT INTO Orders (customer_id, order_type, rental_expiration, order_status, total_amount) " +
                            "VALUES (?, ?, ?, 'Completed', ?)",
                    new String[] {"order_id"}
            );
            orderStmt.setInt(1, customerId);
            orderStmt.setString(2, orderType);
            if (rentalExpiration != null) {
                orderStmt.setDate(3, java.sql.Date.valueOf(rentalExpiration));
            } else {
                orderStmt.setNull(3, java.sql.Types.DATE);
            }
            orderStmt.setDouble(4, CartManager.getInstance().getTotal());
            orderStmt.executeUpdate();


            // Get generated order_id
            generatedKeys = orderStmt.getGeneratedKeys();
            int orderId = -1;
            if (generatedKeys.next()) {
                orderId = generatedKeys.getInt(1);
            } else {
                throw new SQLException("Failed to get order ID");
            }
            generatedKeys.close();
            orderStmt.close();


            // Step 3: Create OrderDetails and update movie availability
            for (CartItem item : CartManager.getInstance().getItems()) {
                double lineTotal = item.getTotal();


                // Insert order details
                orderDetailsStmt = conn.prepareStatement(
                        "INSERT INTO OrderDetails (order_id, movie_id, quantity, unit_price, line_total) " +
                                "VALUES (?, ?, ?, ?, ?)"
                );
                orderDetailsStmt.setInt(1, orderId);
                orderDetailsStmt.setInt(2, item.getMovie().getId());
                orderDetailsStmt.setInt(3, item.getQty());
                orderDetailsStmt.setDouble(4, item.getPrice());
                orderDetailsStmt.setDouble(5, lineTotal);
                orderDetailsStmt.executeUpdate();
                orderDetailsStmt.close();


                // Update movie availability to 'N' (unavailable after purchase)
                updateMovieStmt = conn.prepareStatement(
                        "UPDATE Movie SET is_available = 'N' WHERE movie_id = ?"
                );
                updateMovieStmt.setInt(1, item.getMovie().getId());
                updateMovieStmt.executeUpdate();
                updateMovieStmt.close();
            }


            // Step 4: Create Payment record
            paymentStmt = conn.prepareStatement(
                    "INSERT INTO Payment (order_id, amount, payment_method, payment_status) " +
                            "VALUES (?, ?, ?, 'Completed')"
            );
            paymentStmt.setInt(1, orderId);
            paymentStmt.setDouble(2, CartManager.getInstance().getTotal());
            paymentStmt.setString(3, paymentMethodBox.getValue());
            paymentStmt.executeUpdate();
            paymentStmt.close();


            // Commit transaction
            conn.commit();


            // Show success message
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Success");
            success.setHeaderText("Purchase Complete!");
            success.setContentText(String.format(
                    "Thank you for your purchase!\n\n" +
                            "Order ID: %d\n" +
                            "Items purchased: %d\n" +
                            "Total amount: $%.2f\n" +
                            "Order Type: %s\n" +
                            (orderType.equals("rental") ? "Rental expires: " + rentalExpiration + "\n" : "") +
                            "\nA confirmation email will be sent to: %s",
                    orderId,
                    CartManager.getInstance().getItemCount(),
                    CartManager.getInstance().getTotal(),
                    orderType,
                    customerEmail
            ));
            success.showAndWait();


            // Clear cart and close
            CartManager.getInstance().clear();
            cartStage.close();


        } catch (SQLException ex) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException e) {
                e.printStackTrace();
            }


            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Transaction Error");
            alert.setHeaderText("Failed to process transaction");
            alert.setContentText("Database error: " + ex.getMessage());
            alert.showAndWait();


        } finally {
            try {
                if (generatedKeys != null) generatedKeys.close();
                if (checkStmt != null) checkStmt.close();
                if (orderStmt != null) orderStmt.close();
                if (orderDetailsStmt != null) orderDetailsStmt.close();
                if (paymentStmt != null) paymentStmt.close();
                if (updateMovieStmt != null) updateMovieStmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

}}