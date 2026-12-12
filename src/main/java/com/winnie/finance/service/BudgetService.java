package com.winnie.finance.service;

import com.winnie.finance.config.DBConnection;
import com.winnie.finance.model.Budget;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BudgetService {

    // ADD NEW BUDGET
    public boolean addBudget(Budget budget) {

        String sql = """
            INSERT INTO budgets
            (category, budget_amount, month, year)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, budget.getCategory());
            pst.setBigDecimal(2, budget.getBudgetAmount());
            pst.setInt(3, budget.getMonth());
            pst.setInt(4, budget.getYear());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // GET BUDGETS FOR A PARTICULAR MONTH
    public List<Budget> getBudgets(int month, int year) {

        List<Budget> budgets = new ArrayList<>();

        String sql = """
            SELECT * FROM budgets
            WHERE month = ? AND year = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, month);
            pst.setInt(2, year);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                Budget budget = new Budget(
                        rs.getInt("budget_id"),
                        rs.getString("category"),
                        rs.getBigDecimal("budget_amount"),
                        rs.getInt("month"),
                        rs.getInt("year")
                );

                budgets.add(budget);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return budgets;
    }

    // DELETE BUDGET
    public boolean deleteBudget(int budgetId) {

        String sql = "DELETE FROM budgets WHERE budget_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, budgetId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
// GET TOTAL EXPENSES FOR A CATEGORY
public java.math.BigDecimal getSpentByCategory(
        String category, int month, int year) {

    String sql = """
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE transaction_type = 'EXPENSE'
        AND category = ?
        AND MONTH(transaction_date) = ?
        AND YEAR(transaction_date) = ?
    """;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, category);
        pst.setInt(2, month);
        pst.setInt(3, year);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getBigDecimal(1);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return java.math.BigDecimal.ZERO;
}
}