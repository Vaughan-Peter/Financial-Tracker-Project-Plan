import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Map;

public class Main {
    private static TransactionManager manager = new TransactionManager();
    private static DefaultTableModel transactionTableModel;
    private static DefaultTableModel categoryTableModel;

    public static void main(String[] args) {
        // Create main frame
        JFrame frame = new JFrame("Financial Tracker");
        frame.setSize(800, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Transaction table (raw data)
        transactionTableModel = new DefaultTableModel(new String[]{"Date", "Type", "Category", "Amount"}, 0);
        JTable transactionTable = new JTable(transactionTableModel);
        refreshTransactionTable();
        frame.add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        // Category summary table
        categoryTableModel = new DefaultTableModel(new String[]{"Category", "Total"}, 0);
        JTable categoryTable = new JTable(categoryTableModel);
        refreshCategoryTable();
        frame.add(new JScrollPane(categoryTable), BorderLayout.EAST);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 5));
        JTextField dateField = new JTextField("YYYY-MM-DD");
        JTextField categoryField = new JTextField("Category");
        JTextField amountField = new JTextField("0.0");
        JButton incomeButton = new JButton("Add Income");
        JButton expenseButton = new JButton("Add Expense");

        inputPanel.add(dateField);
        inputPanel.add(categoryField);
        inputPanel.add(amountField);
        inputPanel.add(incomeButton);
        inputPanel.add(expenseButton);

        frame.add(inputPanel, BorderLayout.NORTH);

        // Balance label
        JLabel balanceLabel = new JLabel("Balance: $0.0");
        frame.add(balanceLabel, BorderLayout.SOUTH);

        // Button actions
        incomeButton.addActionListener((ActionEvent e) -> {
            addTransaction("income", categoryField.getText(), amountField.getText(), dateField.getText());
            refreshTransactionTable();
            refreshCategoryTable();
            updateBalance(balanceLabel);
        });

        expenseButton.addActionListener((ActionEvent e) -> {
            addTransaction("expense", categoryField.getText(), amountField.getText(), dateField.getText());
            refreshTransactionTable();
            refreshCategoryTable();
            updateBalance(balanceLabel);
        });

        // Initialize UI
        updateBalance(balanceLabel);
        frame.setVisible(true);
    }

    // Add transaction to manager
    private static void addTransaction(String type, String category, String amountText, String date) {
        try {
            double amount = Double.parseDouble(amountText);
            Transaction t = new Transaction(type, category, amount, date);
            manager.addTransaction(t);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Invalid amount. Please enter a number.");
        }
    }

    // Refresh transaction table
    private static void refreshTransactionTable() {
        transactionTableModel.setRowCount(0);
        for (Transaction t : manager.getTransactions()) {
            transactionTableModel.addRow(new Object[]{t.date, t.type, t.category, t.amount});
        }
    }

    // Refresh category table
    private static void refreshCategoryTable() {
        categoryTableModel.setRowCount(0);
        Map<String, Double> summary = manager.getSummary();
        for (String category : summary.keySet()) {
            if (!category.equals("BALANCE")) {
                categoryTableModel.addRow(new Object[]{category, summary.get(category)});
            }
        }
    }

    // Update balance label
    private static void updateBalance(JLabel label) {
        Map<String, Double> summary = manager.getSummary();
        label.setText("Balance: $" + summary.getOrDefault("BALANCE", 0.0));
    }
}