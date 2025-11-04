package finance.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class Wallet implements Serializable {
    @Serial
    private static final long serialVersionUID = 2L;

    private double balance;
    private final List<Transaction> transactions;
    private final Map<String, Budget> budgets;

    public Wallet() {
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }

    // Getters
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }
    public Map<String, Budget> getBudgets() { return budgets; }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);

        if (transaction.getType() == TransactionType.INCOME) {
            balance += transaction.getAmount();
        } else {
            balance -= transaction.getAmount();

            Budget budget = budgets.get(transaction.getCategory());
            if (budget != null) {
                budget.addExpense(transaction.getAmount());
            }
        }
    }

    public void addBudget(Budget budget) {
        budgets.put(budget.getCategory(), budget);
    }

    public void updateBudgetSpent() {
        for (Budget budget : budgets.values()) {
            budget.setSpent(0.0);
        }

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                Budget budget = budgets.get(transaction.getCategory());
                if (budget != null) {
                    budget.addExpense(transaction.getAmount());
                }
            }
        }
    }
}