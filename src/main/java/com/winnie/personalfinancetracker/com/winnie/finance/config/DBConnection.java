package com.winnie.finance.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            System.getenv("FINANCE_DB_URL");

    private static final String USER =
            System.getenv("FINANCE_DB_USER");

    private static final String PASSWORD =
            System.getenv("FINANCE_DB_PASSWORD");

    public static Connection getConnection() {

        if (URL == null || USER == null || PASSWORD == null) {
            System.out.println("Database environment variables are missing!");
            return null;
        }

        try {
            Connection conn = DriverManager.getConnection(
                    URL, USER, PASSWORD
            );

            System.out.println("Database connected successfully!");
            return conn;

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}