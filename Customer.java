package com.example.demo4;

import java.util.Date;

public class Customer {
    private int customerId;
    private String customerName;
    private String email;
    private String role;
    private String accountStatus;
    private Date creationDate;

    // Constructor including all fields
    public Customer(int customerId, String customerName, String email, String role, String accountStatus, Date creationDate) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
        this.role = role;
        this.accountStatus = accountStatus;
        this.creationDate = creationDate;
    }

    // Getters and setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public Date getCreationDate() { return creationDate; }
    public void setCreationDate(Date creationDate) { this.creationDate = creationDate; }

    @Override
    public String toString() {
        return String.format("Customer[id=%d, name=%s, email=%s, role=%s, status=%s, created=%s]",
                customerId, customerName, email, role, accountStatus, creationDate);
    }
}
