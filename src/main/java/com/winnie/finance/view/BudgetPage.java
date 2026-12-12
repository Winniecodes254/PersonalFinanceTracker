package com.winnie.finance.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.winnie.finance.model.Budget;
import com.winnie.finance.service.BudgetService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

public class BudgetPage extends JFrame {

    private final Color NAVY = new Color(35, 39, 65);
    private final Color PURPLE = new Color(112, 82, 255);
    private final Color BACKGROUND = new Color(247, 248, 252);
    private final Color GREEN = new Color(30, 170, 125);
    private final Color RED = new Color(235, 90, 105);

    private JTable budgetTable;
    private JLabel totalBudgetLabel;
private JLabel totalSpentLabel;
private JLabel totalRemainingLabel;
    
    private final BudgetService budgetService = new BudgetService();
private final int currentMonth = LocalDate.now().getMonthValue();
private final int currentYear = LocalDate.now().getYear();
    public BudgetPage() {

        setTitle("FinanceFlow - Budget Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
mainPanel.setBackground(BACKGROUND);
mainPanel.setBorder(new EmptyBorder(30, 35, 30, 35));

JPanel headingPanel = new JPanel();
headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
headingPanel.setBackground(BACKGROUND);

JLabel heading = new JLabel("Budget Management");
heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
heading.setForeground(NAVY);

JLabel subtitle = new JLabel(
        "Plan your spending and stay in control of your money."
);
subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
subtitle.setForeground(Color.GRAY);

headingPanel.add(heading);
headingPanel.add(Box.createVerticalStrut(8));
headingPanel.add(subtitle);

// INITIALIZE SUMMARY LABELS
totalBudgetLabel = new JLabel("KSh 0.00");
totalSpentLabel = new JLabel("KSh 0.00");
totalRemainingLabel = new JLabel("KSh 0.00");

// CREATE SUMMARY CARDS
JPanel summaryPanel = new JPanel(
        new GridLayout(1, 3, 15, 15)
);

summaryPanel.setBackground(BACKGROUND);

summaryPanel.add(
        createSummaryCard("TOTAL BUDGET", totalBudgetLabel, PURPLE)
);

summaryPanel.add(
        createSummaryCard("TOTAL SPENT", totalSpentLabel, RED)
);

summaryPanel.add(
        createSummaryCard("TOTAL REMAINING", totalRemainingLabel, GREEN)
);

headingPanel.add(Box.createVerticalStrut(25));
headingPanel.add(summaryPanel);

mainPanel.add(headingPanel, BorderLayout.NORTH);String[] columns = {
    "ID",
    "CATEGORY",
    "MONTHLY BUDGET",
    "AMOUNT SPENT",
    "REMAINING",
    "STATUS",
    "PROGRESS"
};
budgetTable = new JTable(
        new DefaultTableModel(
                new Object[][]{},
                columns
        )
);

budgetTable.setRowHeight(42);
budgetTable.setFont(
        new Font("Segoe UI", Font.PLAIN, 13)
);

budgetTable.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
);

budgetTable.getTableHeader().setBackground(
        new Color(235, 235, 245)
);

budgetTable.setFillsViewportHeight(true);
budgetTable.getColumnModel().getColumn(6)
        .setCellRenderer(new ProgressRenderer());

budgetTable.getColumnModel().getColumn(6)
        .setPreferredWidth(130);
budgetTable.getColumnModel().getColumn(5)
        .setCellRenderer(new DefaultTableCellRenderer() {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        Component component =
                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column
                );

        if (!isSelected) {

            component.setBackground(Color.WHITE);

            if ("On Track".equals(value)) {
                component.setForeground(new Color(30, 160, 100));

            } else if ("Near Limit".equals(value)) {
                component.setForeground(new Color(230, 145, 30));

            } else if ("Exceeded".equals(value)) {
                component.setForeground(new Color(220, 65, 80));
            }

        }

        setFont(new Font("Segoe UI", Font.BOLD, 12));

        return component;
    }
});
budgetTable.getColumnModel().getColumn(0).setMinWidth(0);
budgetTable.getColumnModel().getColumn(0).setMaxWidth(0);
budgetTable.getColumnModel().getColumn(0).setWidth(0);

JScrollPane scrollPane = new JScrollPane(budgetTable);

scrollPane.setBorder(
        BorderFactory.createEmptyBorder()
);

mainPanel.add(scrollPane, BorderLayout.CENTER);
JPanel buttonPanel = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 12, 10)
);

buttonPanel.setBackground(BACKGROUND);

JButton addBudgetButton = new JButton("Set New Budget");
JButton refreshButton = new JButton("Refresh");
JButton deleteBudgetButton = new JButton("Delete Budget");

JButton[] buttons = {
    addBudgetButton,
    refreshButton,
    deleteBudgetButton
};

for (JButton button : buttons) {
    button.setFont(new Font("Segoe UI", Font.BOLD, 12));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(155, 40));
}

addBudgetButton.setBackground(PURPLE);
addBudgetButton.setForeground(Color.WHITE);

refreshButton.setBackground(NAVY);
refreshButton.setForeground(Color.WHITE);

deleteBudgetButton.setBackground(RED);
deleteBudgetButton.setForeground(Color.WHITE);

buttonPanel.add(addBudgetButton);
buttonPanel.add(refreshButton);
buttonPanel.add(deleteBudgetButton);

mainPanel.add(buttonPanel, BorderLayout.SOUTH);
add(mainPanel);
loadBudgets();
refreshButton.addActionListener(e -> loadBudgets());
addBudgetButton.addActionListener(e -> {

    JTextField categoryField = new JTextField();
    JTextField amountField = new JTextField();

    Object[] fields = {
        "Category:", categoryField,
        "Budget Amount (KSh):", amountField
    };

    int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Set New Budget",
            JOptionPane.OK_CANCEL_OPTION
    );

    if (result == JOptionPane.OK_OPTION) {

        try {

            String category = categoryField.getText().trim();
            BigDecimal amount = new BigDecimal(
                    amountField.getText().trim()
            );

            if (category.isEmpty() || amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Enter a category and a budget amount greater than zero."
                );
                return;
            }

            Budget budget = new Budget(
                    category,
                    amount,
                    currentMonth,
                    currentYear
            );

            if (budgetService.addBudget(budget)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Budget saved successfully!"
                );

                loadBudgets();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not save budget."
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid budget amount."
            );
        }
    }
});
deleteBudgetButton.addActionListener(e -> {

    int selectedRow = budgetTable.getSelectedRow();

    if (selectedRow == -1) {

        JOptionPane.showMessageDialog(
                this,
                "Please select a budget to delete."
        );

        return;
    }

    int budgetId = (int) budgetTable.getValueAt(
            selectedRow, 0
    );

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this budget?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {

        if (budgetService.deleteBudget(budgetId)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Budget deleted successfully!"
            );

            loadBudgets();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete budget."
            );
        }
    }
});
    }
    // LOAD BUDGETS FROM DATABASE
private void loadBudgets() {

    DefaultTableModel model =
            (DefaultTableModel) budgetTable.getModel();

    model.setRowCount(0);

    List<Budget> budgets =
            budgetService.getBudgets(currentMonth, currentYear);

    NumberFormat currency =
            NumberFormat.getNumberInstance(Locale.US);
BigDecimal totalBudget = BigDecimal.ZERO;
BigDecimal totalSpent = BigDecimal.ZERO;
    for (Budget budget : budgets) {

        BigDecimal spent =
                budgetService.getSpentByCategory(
                        budget.getCategory(),
                        currentMonth,
                        currentYear
                );
totalBudget = totalBudget.add(
        budget.getBudgetAmount()
);

totalSpent = totalSpent.add(spent);
        BigDecimal remaining =
                budget.getBudgetAmount().subtract(spent);

        String status;

        if (spent.compareTo(budget.getBudgetAmount()) > 0) {
            status = "Exceeded";
        } else if (spent.compareTo(
                budget.getBudgetAmount().multiply(
                        new BigDecimal("0.80")
                )) >= 0) {
            status = "Near Limit";
        } else {
            status = "On Track";
        }

        int progress = (int) Math.round(
        spent.doubleValue()
        / budget.getBudgetAmount().doubleValue()
        * 100
);

model.addRow(new Object[]{
    budget.getBudgetId(),
    budget.getCategory(),
    "KSh " + currency.format(budget.getBudgetAmount()),
    "KSh " + currency.format(spent),
    "KSh " + currency.format(remaining),
    status,
    progress
});
    }
          BigDecimal totalRemaining =
        totalBudget.subtract(totalSpent);

totalBudgetLabel.setText(
        "KSh " + currency.format(totalBudget)
);

totalSpentLabel.setText(
        "KSh " + currency.format(totalSpent)
);

totalRemainingLabel.setText(
        "KSh " + currency.format(totalRemaining)
);
}
// CUSTOM PROGRESS BAR RENDERER
private static class ProgressRenderer extends JProgressBar
        implements javax.swing.table.TableCellRenderer {

    public ProgressRenderer() {
        super(0, 100);

        setStringPainted(true);
        setForeground(new Color(30, 170, 125));
        setBackground(new Color(235, 235, 245));
        setFont(new Font("Segoe UI", Font.BOLD, 11));
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        int progress = (int) value;

        setValue(Math.min(progress, 100));
        setString(progress + "%");

        if (progress >= 100) {
            setForeground(new Color(220, 65, 80));
        } else if (progress >= 80) {
            setForeground(new Color(230, 145, 30));
        } else {
            setForeground(new Color(30, 170, 125));
        }

        return this;
    }
}
// CREATE BUDGET SUMMARY CARD
private JPanel createSummaryCard(
        String title, JLabel amountLabel, Color accent) {

    JPanel card = new JPanel();

    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);

    card.setBorder(
            new EmptyBorder(20, 22, 20, 22)
    );

    JLabel titleLabel = new JLabel(title);

    titleLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
    );

    titleLabel.setForeground(Color.GRAY);

    amountLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 23)
    );

    amountLabel.setForeground(accent);

    card.add(titleLabel);
    card.add(Box.createVerticalStrut(15));
    card.add(amountLabel);

    return card;
}
}