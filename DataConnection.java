package com.example.demo4;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataConnection {
    private static final String URL =
            "jdbc:oracle:thin:@oracle12c.cs.torontomu.ca:1521:orcl12c";

    private static final String USER = "a5balaku";
    private static final String PASS = "06161546";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}