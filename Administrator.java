package com.example.demo4;

public class Administrator {
    private int adminId;
    private String adminName;
    private String email;
    private String password;
    private String adminRole;

    public Administrator(int adminId, String adminName, String email, String password, String adminRole) {
        this.adminId = adminId;
        this.adminName = adminName;
        this.email = email;
        this.password = password;
        this.adminRole = adminRole;
    }

    public int getAdminId() { return adminId; }
    public String getAdminName() { return adminName; }
}
