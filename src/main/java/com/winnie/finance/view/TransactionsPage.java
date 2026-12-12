package com.winnie.finance.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.winnie.finance.service.TransactionService;
import com.winnie.finance.model.Transaction;

public class TransactionsPage extends JFrame {

    private final Color NAVY = new Color(35, 39, 65);
    private final Color PURPLE = new Color(112, 82, 255);
    private final Color BACKGROUND = new Color(247, 248, 252);

    private final TransactionService transactionService =
            new TransactionService();

    private JTable transactionTable;
    private JTextField searchField;
    private JComboBox<String> filterBox;

    public TransactionsPage() {

        setTitle("FinanceFlow - Transactions");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
mainPanel.setBackground(BACKGROUND);
mainPanel.setBorder(new EmptyBorder(30, 35, 30, 35));

JPanel topPanel = new JPanel(new BorderLayout());
topPanel.setBackground(BACKGROUND);

JLabel heading = new JLabel("Transactions");
heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
heading.setForeground(NAVY);

JLabel subtitle = new JLabel(
        "View and manage all your income and expenses."
);
subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
subtitle.setForeground(Color.GRAY);

JPanel headingPanel = new JPanel();
headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
headingPanel.setBackground(BACKGROUND);

headingPanel.add(heading);
headingPanel.add(Box.createVerticalStrut(8));
headingPanel.add(subtitle);

topPanel.add(headingPanel, BorderLayout.WEST);

JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
searchPanel.setBackground(BACKGROUND);

searchField = new JTextField(18);
searchField.setPreferredSize(new Dimension(200, 38));
searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

String[] filters = {
    "All Transactions",
    "INCOME",
    "EXPENSE"
};

filterBox = new JComboBox<>(filters);
filterBox.setPreferredSize(new Dimension(150, 38));

searchPanel.add(searchField);
searchPanel.add(filterBox);

topPanel.add(searchPanel, BorderLayout.EAST);

mainPanel.add(topPanel, BorderLayout.NORTH);
String[] columns = {
    "ID",
    "TYPE",
    "CATEGORY",
    "DESCRIPTION",
    "DATE",
    "AMOUNT"
};

transactionTable = new JTable(
        new DefaultTableModel(
                new Object[][]{},
                columns
        )
);

transactionTable.setRowHeight(40);
transactionTable.setFont(
        new Font("Segoe UI", Font.PLAIN, 13)
);

transactionTable.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
);

transactionTable.getTableHeader().setBackground(
        new Color(235, 235, 245)
);

transactionTable.setSelectionBackground(
        new Color(225, 218, 255)
);

transactionTable.setGridColor(
        new Color(235, 235, 240)
);

transactionTable.setFillsViewportHeight(true);

JScrollPane scrollPane = new JScrollPane(transactionTable);

scrollPane.setBorder(
        BorderFactory.createEmptyBorder()
);

mainPanel.add(scrollPane, BorderLayout.CENTER);
JPanel buttonPanel = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 12, 10)
);

buttonPanel.setBackground(BACKGROUND);
JButton addButton = new JButton("Add Transaction");

JButton refreshButton = new JButton("Refresh");

JButton editButton = new JButton("Edit Transaction");
JButton deleteButton = new JButton("Delete Transaction");
editButton.addActionListener(e -> editSelectedTransaction());
deleteButton.addActionListener(e -> deleteSelectedTransaction());
addButton.addActionListener(e -> {

    AddTransactionForm form = new AddTransactionForm();

    form.addWindowListener(new java.awt.event.WindowAdapter() {

        @Override
        public void windowClosed(java.awt.event.WindowEvent e) {
            loadTransactions();
        }
    });

    form.setVisible(true);
});
refreshButton.addActionListener(e -> loadTransactions());
searchField.addActionListener(e -> searchTransactions());
filterBox.addActionListener(e -> searchTransactions());
JButton[] buttons = {
    addButton,
    refreshButton,
    editButton,
    deleteButton
};

for (JButton button : buttons) {
    button.setFont(new Font("Segoe UI", Font.BOLD, 12));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(155, 40));
}
addButton.setBackground(new Color(30, 170, 125));
addButton.setForeground(Color.WHITE);
refreshButton.setBackground(PURPLE);
refreshButton.setForeground(Color.WHITE);

editButton.setBackground(NAVY);
editButton.setForeground(Color.WHITE);

deleteButton.setBackground(new Color(220, 65, 80));
deleteButton.setForeground(Color.WHITE);

buttonPanel.add(addButton);
buttonPanel.add(refreshButton);
buttonPanel.add(editButton);
buttonPanel.add(deleteButton);
mainPanel.add(buttonPanel, BorderLayout.SOUTH);
loadTransactions();
add(mainPanel);

    }
    private void loadTransactions() {

    DefaultTableModel model =
            (DefaultTableModel) transactionTable.getModel();

    model.setRowCount(0);

    List<Transaction> transactions =
            transactionService.getAllTransactions();

    for (Transaction transaction : transactions) {

        model.addRow(new Object[]{
            transaction.getTransactionId(),
            transaction.getTransactionType(),
            transaction.getCategory(),
            transaction.getDescription(),
            transaction.getTransactionDate(),
            "KSh " + transaction.getAmount()
        });

    }
}
    private void searchTransactions() {

    DefaultTableModel model =
            (DefaultTableModel) transactionTable.getModel();

    model.setRowCount(0);

    String keyword = searchField.getText()
            .trim().toLowerCase();

    String selectedFilter =
            filterBox.getSelectedItem().toString();

    List<Transaction> transactions =
            transactionService.getAllTransactions();

    for (Transaction transaction : transactions) {

        boolean matchesSearch =
                transaction.getCategory().toLowerCase().contains(keyword)
                || (transaction.getDescription() != null
                && transaction.getDescription().toLowerCase().contains(keyword));

        boolean matchesFilter =
                selectedFilter.equals("All Transactions")
                || transaction.getTransactionType().equals(selectedFilter);

        if (matchesSearch && matchesFilter) {

            model.addRow(new Object[]{
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                transaction.getCategory(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                "KSh " + transaction.getAmount()
            });
        }
    }
}
    private void editSelectedTransaction() {

    int selectedRow = transactionTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Please select a transaction to edit."
        );
        return;
    }

    int id = Integer.parseInt(
            transactionTable.getValueAt(selectedRow, 0).toString()
    );

    String currentType =
            transactionTable.getValueAt(selectedRow, 1).toString();

    String currentCategory =
            transactionTable.getValueAt(selectedRow, 2).toString();

    String currentDescription =
            transactionTable.getValueAt(selectedRow, 3).toString();

    String currentDate =
            transactionTable.getValueAt(selectedRow, 4).toString();

    String currentAmount =
            transactionTable.getValueAt(selectedRow, 5).toString()
                    .replace("KSh ", "").replace(",", "").trim();

    JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"INCOME", "EXPENSE"}
    );

    typeBox.setSelectedItem(currentType);

    JTextField amountField = new JTextField(currentAmount);
    JTextField categoryField = new JTextField(currentCategory);
    JTextField descriptionField = new JTextField(currentDescription);
    JTextField dateField = new JTextField(currentDate);

    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));

    panel.add(new JLabel("Transaction Type:"));
    panel.add(typeBox);

    panel.add(new JLabel("Amount:"));
    panel.add(amountField);

    panel.add(new JLabel("Category:"));
    panel.add(categoryField);

    panel.add(new JLabel("Description:"));
    panel.add(descriptionField);

    panel.add(new JLabel("Date (YYYY-MM-DD):"));
    panel.add(dateField);

    int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Edit Transaction",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {

        try {

            BigDecimal amount =
                    new BigDecimal(amountField.getText().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0
                    || categoryField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter a valid amount and category."
                );
                return;
            }

            Transaction transaction = new Transaction(
                    id,
                    typeBox.getSelectedItem().toString(),
                    amount,
                    categoryField.getText().trim(),
                    descriptionField.getText().trim(),
                    LocalDate.parse(dateField.getText().trim())
            );

            if (transactionService.updateTransaction(transaction)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Transaction updated successfully!"
                );

                loadTransactions();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update transaction."
                );
            }

        } catch (NumberFormatException
                | java.time.DateTimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount and date."
            );
        }
    }
}
    private void deleteSelectedTransaction() {

    int selectedRow = transactionTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Please select a transaction to delete."
        );
        return;
    }

    int id = Integer.parseInt(
            transactionTable.getValueAt(selectedRow, 0).toString()
    );

    int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this transaction?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if (confirmation == JOptionPane.YES_OPTION) {

        if (transactionService.deleteTransaction(id)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Transaction deleted successfully!"
            );

            loadTransactions();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete transaction."
            );
        }
    }
}
}