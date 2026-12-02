
package com.smartexpense.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:sqlite:smart_expense.db";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase()
            throws SQLException {

        // Transactions table
        String transactionSQL = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    type TEXT NOT NULL,
                    amount REAL NOT NULL,
                    category TEXT,
                    description TEXT,
                    transaction_date TEXT DEFAULT CURRENT_DATE
                )
                """;

        // Monthly budget table
        String budgetSQL = """
                CREATE TABLE IF NOT EXISTS monthly_budget (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    month TEXT NOT NULL UNIQUE,
                    amount REAL NOT NULL
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            // Create transactions table
            statement.execute(transactionSQL);

            // Create monthly budget table
            statement.execute(budgetSQL);

            System.out.println(
                    "Database initialized successfully!"
            );
        }
    }
}
