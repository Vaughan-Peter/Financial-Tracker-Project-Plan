import java.io.*;
import java.util.*;

// Handles storage, loading, and summary logic for transactions
public class TransactionManager {
    private static final String FILE_NAME = "transactions.csv";
    private final List<Transaction> transactions = new ArrayList<>();

    public TransactionManager() {
        loadTransactions();
    }

    // Add a new transaction
    public void addTransaction(Transaction t) {
        transactions.add(t);
        saveTransactions();
    }

    // Return all transactions
    public List<Transaction> getTransactions() {
        return transactions;
    }

    // Compute balance and totals per category
    public Map<String, Double> getSummary() {
        double balance = 0;
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Transaction t : transactions) {
            double signedAmount = t.type.equals("income") ? t.amount : -t.amount;
            balance += signedAmount;
            categoryTotals.put(t.category, categoryTotals.getOrDefault(t.category, 0.0) + signedAmount);
        }

        categoryTotals.put("BALANCE", balance);
        return categoryTotals;
    }

    // Save transactions to CSV
    private void saveTransactions() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Transaction t : transactions) {
                writer.println(t.type + "," + t.category + "," + t.amount + "," + t.date);
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    // Load transactions from CSV
    private void loadTransactions() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String[] parts = fileScanner.nextLine().split(",");
                if (parts.length == 4) {
                    transactions.add(new Transaction(parts[0], parts[1],
                            Double.parseDouble(parts[2]), parts[3]));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }
}