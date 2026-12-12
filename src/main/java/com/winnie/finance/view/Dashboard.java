package com.winnie.finance.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.winnie.finance.service.TransactionService;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import com.winnie.finance.model.Transaction;
import com.winnie.finance.view.BudgetPage;

public class Dashboard extends JFrame {

    private final Color PURPLE = new Color(112, 82, 255);
    private final Color NAVY = new Color(35, 39, 65);
    private final Color BACKGROUND = new Color(247, 248, 252);
    private final Color MUTED = new Color(135, 140, 160);
    private final Color GREEN = new Color(30, 170, 125);
    private final Color RED = new Color(235, 90, 105);
        private final TransactionService transactionService =
            new TransactionService();

    private JLabel balanceAmount;
    private JLabel incomeAmount;
    private JLabel expenseAmount;
    private JTable transactionTable;

    public Dashboard() {

        setTitle("FinanceFlow - Personal Finance Tracker");
        setSize(1350, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // MAIN BACKGROUND
        JPanel background = new JPanel(new BorderLayout());
        background.setBackground(BACKGROUND);

        // TOP NAVIGATION
        background.add(createNavigationBar(), BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(35, 45, 35, 45));

        // HEADER
        JLabel title = new JLabel("Financial Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Track your money and make smarter financial decisions."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);

        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(30));

        // FINANCIAL SUMMARY CARDS
        JPanel cards = new JPanel(new GridLayout(1, 3, 22, 22));
        cards.setBackground(BACKGROUND);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

      JPanel balanceCard = createCard(
        "TOTAL BALANCE",
        "KSh 0.00",
        "Your available money",
        PURPLE
);

JPanel incomeCard = createCard(
        "TOTAL INCOME",
        "KSh 0.00",
        "Money received",
        GREEN
);

JPanel expenseCard = createCard(
        "TOTAL EXPENSES",
        "KSh 0.00",
        "Money spent",
        RED
);

cards.add(balanceCard);
cards.add(incomeCard);
cards.add(expenseCard);
        content.add(cards);
        content.add(Box.createVerticalStrut(30));

        // ANALYTICS SECTION
        JLabel analyticsTitle = new JLabel("Financial Analytics");
        analyticsTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        analyticsTitle.setForeground(NAVY);

        content.add(analyticsTitle);
        content.add(Box.createVerticalStrut(15));

        JPanel analytics = new JPanel(new GridLayout(1, 2, 22, 22));
        analytics.setBackground(BACKGROUND);
        analytics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        analytics.add(createAnalyticsCard(
                "Income Overview",
                "Your income activity will appear here."
        ));

        analytics.add(createAnalyticsCard(
                "Expense Overview",
                "Your spending activity will appear here."
        ));

        content.add(analytics);
        content.add(Box.createVerticalStrut(30));

        // RECENT TRANSACTIONS
        JLabel transactionTitle = new JLabel("Recent Transactions");
        transactionTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        transactionTitle.setForeground(NAVY);

        content.add(transactionTitle);
        content.add(Box.createVerticalStrut(15));

        String[] columns = {
            "|TYPE", "CATEGORY", "DESCRIPTION", "DATE", "AMOUNT"
        };
transactionTable = new JTable(
        new DefaultTableModel(
                new Object[][]{},
                columns
        )
);
        transactionTable.setRowHeight(38);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        transactionTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        transactionTable.getTableHeader().setBackground(
                new Color(235, 235, 245)
        );
       transactionTable.setFillsViewportHeight(true);

       JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setPreferredSize(new Dimension(1000, 180));
        scrollPane.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 180)
        );

        content.add(scrollPane);

        // ADD SCROLLING
        JScrollPane mainScroll = new JScrollPane(content);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);

        background.add(mainScroll, BorderLayout.CENTER);

        add(background);
        loadFinancialSummary();
        loadTransactions();
    }

    // HORIZONTAL NAVIGATION
    private JPanel createNavigationBar() {

        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(Color.WHITE);
        nav.setBorder(new EmptyBorder(20, 40, 20, 40));

        JLabel logo = new JLabel("FinanceFlow");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(PURPLE);

        JPanel menu = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 18, 0)
        );
        menu.setBackground(Color.WHITE);

        String[] items = {
            "Dashboard", "Transactions", "Income",
            "Expenses", "Budgets", "Reports"
        };

        for (String item : items) {

            JButton button = new JButton(item);

            button.setFont(
                    new Font("Segoe UI", Font.BOLD, 13)
            );

            button.setForeground(
                    item.equals("Dashboard") ? PURPLE : NAVY
            );

            button.setBackground(Color.WHITE);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
            );
if (item.equals("Transactions")) {

    button.addActionListener(e -> {
        TransactionsPage page = new TransactionsPage();
        page.setVisible(true);
    });

}
if (item.equals("Budgets")) {

    button.addActionListener(e -> {
        try {
            BudgetPage page = new BudgetPage();
            page.setVisible(true);

            System.out.println("Budget page opened successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Budget Page Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    });

}            menu.add(button);
        }

        nav.add(logo, BorderLayout.WEST);
        nav.add(menu, BorderLayout.EAST);

        return nav;
    }

    // FINANCIAL SUMMARY CARD
 private JPanel createCard(
        String title, String amount,
        String description, Color accent) {

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);
    card.setBorder(new EmptyBorder(22, 25, 22, 25));

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    titleLabel.setForeground(MUTED);

    JLabel amountLabel = new JLabel(amount);
    amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 27));
    amountLabel.setForeground(accent);

    // CONNECT CARD TO DATABASE FIGURES
    if (title.equals("TOTAL BALANCE")) {
        balanceAmount = amountLabel;
    } else if (title.equals("TOTAL INCOME")) {
        incomeAmount = amountLabel;
    } else if (title.equals("TOTAL EXPENSES")) {
        expenseAmount = amountLabel;
    }

    JLabel descriptionLabel = new JLabel(description);
    descriptionLabel.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
    );
    descriptionLabel.setForeground(MUTED);

    card.add(titleLabel);
    card.add(Box.createVerticalStrut(12));
    card.add(amountLabel);
    card.add(Box.createVerticalStrut(8));
    card.add(descriptionLabel);

    return card;
}
    // ANALYTICS CARD
    private JPanel createAnalyticsCard(
            String title, String description) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);

        JLabel message = new JLabel(description);
        message.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        message.setForeground(MUTED);

        card.add(heading);
        card.add(Box.createVerticalStrut(25));
        card.add(message);

        return card;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Dashboard().setVisible(true);
        });
    }
    private void loadFinancialSummary() {

    BigDecimal income =
            transactionService.getTotalByType("INCOME");

    BigDecimal expenses =
            transactionService.getTotalByType("EXPENSE");

    BigDecimal balance = income.subtract(expenses);

    NumberFormat formatter =
            NumberFormat.getNumberInstance(Locale.US);

    formatter.setMinimumFractionDigits(2);
    formatter.setMaximumFractionDigits(2);

    incomeAmount.setText("KSh " + formatter.format(income));
    expenseAmount.setText("KSh " + formatter.format(expenses));
    balanceAmount.setText("KSh " + formatter.format(balance));
}
    private void loadTransactions() {

    DefaultTableModel model =
            (DefaultTableModel) transactionTable.getModel();

    model.setRowCount(0);

    List<Transaction> transactions =
            transactionService.getAllTransactions();

    for (Transaction transaction : transactions) {

        model.addRow(new Object[]{
            transaction.getTransactionType(),
            transaction.getCategory(),
            transaction.getDescription(),
            transaction.getTransactionDate(),
            "KSh " + transaction.getAmount()
        });

    }
}
}