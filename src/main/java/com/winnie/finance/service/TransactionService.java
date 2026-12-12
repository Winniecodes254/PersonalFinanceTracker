package com.winnie.finance.service;

import com.winnie.finance.config.DBConnection;
import com.winnie.finance.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    // SAVE INCOME OR EXPENSE
    public boolean addTransaction(Transaction transaction) {

        String sql = """
                INSERT INTO transactions
                (transaction_type, amount, category, description, transaction_date)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (conn == null) {
                return false;
            }

            pst.setString(1, transaction.getTransactionType());
            pst.setBigDecimal(2, transaction.getAmount());
            pst.setString(3, transaction.getCategory());
            pst.setString(4, transaction.getDescription());
            pst.setDate(5, Date.valueOf(transaction.getTransactionDate()));

            pst.executeUpdate();

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // RETRIEVE ALL TRANSACTIONS
    public List<Transaction> getAllTransactions() {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Transaction transaction = new Transaction(
                        rs.getInt("transaction_id"),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDate("transaction_date").toLocalDate()
                );

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }
    // CALCULATE TOTAL INCOME OR EXPENSES
public java.math.BigDecimal getTotalByType(String type) {

    String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE transaction_type = ?
            """;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, type);

        try (ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return java.math.BigDecimal.ZERO;
}

// CALCULATE AVAILABLE BALANCE
public java.math.BigDecimal getBalance() {

    java.math.BigDecimal income = getTotalByType("INCOME");

    java.math.BigDecimal expenses = getTotalByType("EXPENSE");

    return income.subtract(expenses);
}
// UPDATE EXISTING TRANSACTION
public boolean updateTransaction(Transaction transaction) {

    String sql = """
            UPDATE transactions
            SET transaction_type = ?,
                amount = ?,
                category = ?,
                description = ?,
                transaction_date = ?
            WHERE transaction_id = ?
            """;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, transaction.getTransactionType());
        pst.setBigDecimal(2, transaction.getAmount());
        pst.setString(3, transaction.getCategory());
        pst.setString(4, transaction.getDescription());
        pst.setDate(5, Date.valueOf(transaction.getTransactionDate()));
        pst.setInt(6, transaction.getTransactionId());

        return pst.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
// DELETE TRANSACTION
public boolean deleteTransaction(int transactionId) {

    String sql = """
            DELETE FROM transactions
            WHERE transaction_id = ?
            """;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setInt(1, transactionId);

        return pst.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}