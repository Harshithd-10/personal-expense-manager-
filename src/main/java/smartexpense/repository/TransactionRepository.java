
package com.smartexpense.repository;

import com.smartexpense.database.DatabaseConnection;
import com.smartexpense.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

    // Add transaction
    public void addTransaction(Transaction transaction)
            throws SQLException {

        String sql = """
                INSERT INTO transactions
                (type, amount, category, description, transaction_date)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getType());
            statement.setDouble(2, transaction.getAmount());
            statement.setString(3, transaction.getCategory());
            statement.setString(4, transaction.getDescription());
            statement.setString(5, transaction.getDate());

            statement.executeUpdate();
        }
    }

    // Retrieve all transactions
    public List<Transaction> getAllTransactions()
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT id, type, amount, category,
                       description, transaction_date
                FROM transactions
                ORDER BY id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {

                Transaction transaction = new Transaction(
                        resultSet.getInt("id"),
                        resultSet.getString("type"),
                        resultSet.getDouble("amount"),
                        resultSet.getString("category"),
                        resultSet.getString("description"),
                        resultSet.getString("transaction_date")
                );

                transactions.add(transaction);
            }
        }

        return transactions;
    }

    // Update transaction
    public void updateTransaction(Transaction transaction)
            throws SQLException {

        String sql = """
                UPDATE transactions
                SET type = ?,
                    amount = ?,
                    category = ?,
                    description = ?,
                    transaction_date = ?
                WHERE id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getType());
            statement.setDouble(2, transaction.getAmount());
            statement.setString(3, transaction.getCategory());
            statement.setString(4, transaction.getDescription());
            statement.setString(5, transaction.getDate());
            statement.setInt(6, transaction.getId());

            statement.executeUpdate();
        }
    }

    // Delete transaction
    public void deleteTransaction(int id)
            throws SQLException {

        String sql = """
                DELETE FROM transactions
                WHERE id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            statement.executeUpdate();
        }
    }

    // Save or update monthly budget
    public void saveMonthlyBudget(
            String month,
            double amount) throws SQLException {

        String sql = """
                INSERT INTO monthly_budget (month, amount)
                VALUES (?, ?)
                ON CONFLICT(month)
                DO UPDATE SET amount = excluded.amount
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, month);
            statement.setDouble(2, amount);

            statement.executeUpdate();
        }
    }

    // Get monthly budget
    public double getMonthlyBudget(
            String month) throws SQLException {

        String sql = """
                SELECT amount
                FROM monthly_budget
                WHERE month = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, month);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getDouble("amount");
                }
            }
        }

        return 0;
    }

    // Calculate monthly expenses
    public double getMonthlyExpenses(
            String month) throws SQLException {

        String sql = """
                SELECT COALESCE(SUM(amount), 0)
                FROM transactions
                WHERE type = 'Expense'
                AND substr(transaction_date, 1, 7) = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, month);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getDouble(1);
                }
            }
        }

        return 0;
    }
}
