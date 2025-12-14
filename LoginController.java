package com.example.demo4;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;

public class LoginController {
    private VBox view;

    public LoginController(Stage stage) {

        // Email input
        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        // Password input (admins only)
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password (admin only)");

        Label status = new Label();

        Button loginBtn = new Button("Login");

        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();

            if (email.isEmpty()) {
                status.setText("Email required");
                return;
            }

            try {
                // ---------- ADMIN LOGIN ----------
                if (!password.isEmpty()) {
                    int adminId = authenticateAdmin(email, password);
                    if (adminId != -1) {
                        new AdminController(stage, email).show();
                        return;
                    } else {
                        status.setText("Invalid admin credentials");
                        return;
                    }
                }

                // ---------- CUSTOMER LOGIN ----------
                int customerId = getCustomerId(email);
                if (customerId != -1) {
                    new CustomerController(stage, customerId,email).show();
                    return;
                } else {
                    status.setText("Customer not found");
                }

            } catch (Exception ex) {
                status.setText("Database error");
                ex.printStackTrace();
            }
        });

        view = new VBox(15, emailField, passwordField, loginBtn, status);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.CENTER);
        view.setStyle("-fx-background-color: #f0f0f0;");
    }

    public VBox getView() {
        return view;
    }

    // ----- Authenticate Admin -----
    private int authenticateAdmin(String email, String password) throws Exception {
        Connection conn = DataConnection.getConnection();
        String sql = "SELECT admin_id FROM ADMINISTRATOR WHERE email=? AND password=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, email);
        stmt.setString(2, password);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("admin_id");
        }
        return -1; // Admin not found
    }

    // ----- Get Customer ID by Email -----
    private int getCustomerId(String email) throws Exception {
        Connection conn = DataConnection.getConnection();
        String sql = "SELECT customer_id FROM CUSTOMER WHERE email=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, email);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("customer_id");
        }
        return -1; // Customer not found
    }
}
