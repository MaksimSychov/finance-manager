package finance.service;

import finance.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class WalletService {
    private final AuthService authService;

    public WalletService(AuthService authService) {
        this.authService = authService;
    }

    public boolean addIncome(String category, double amount, String description) {
        if (!authService.isLoggedIn() || amount <= 0) {
            return false;
        }

        User user = authService.getCurrentUser();
        Transaction transaction = new Transaction(category, amount, TransactionType.INCOME, description);
        user.getWallet().addTransaction(transaction);
        return true;
    }

    public boolean addExpense(String category, double amount, String description) {
        if (!authService.isLoggedIn() || amount <= 0) {
            return false;
        }

        User user = authService.getCurrentUser();
        Transaction transaction = new Transaction(category, amount, TransactionType.EXPENSE, description);
        user.getWallet().addTransaction(transaction);
        return true;
    }

    public double getTotalIncome() {
        if (!authService.isLoggedIn()) return 0.0;

        return authService.getCurrentUser().getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpenses() {
        if (!authService.isLoggedIn()) return 0.0;

        return authService.getCurrentUser().getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public Map<String, Double> getIncomeByCategory() {
        if (!authService.isLoggedIn()) return new HashMap<>();

        return authService.getCurrentUser().getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    public Map<String, Double> getExpensesByCategory() {
        if (!authService.isLoggedIn()) return new HashMap<>();

        return authService.getCurrentUser().getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    public List<String> checkAlerts() {
        List<String> alerts = new ArrayList<>();

        if (!authService.isLoggedIn()) return alerts;

        User user = authService.getCurrentUser();
        Wallet wallet = user.getWallet();

        double totalIncome = getTotalIncome();
        double totalExpenses = getTotalExpenses();
        if (totalExpenses > totalIncome) {
            alerts.add("ВНИМАНИЕ: Расходы превышают доходы!");
        }

        for (Budget budget : wallet.getBudgets().values()) {
            if (budget.isExceeded()) {
                alerts.add(String.format("ПРЕВЫШЕН БЮДЖЕТ: Категория '%s' превышена на %.2f",
                        budget.getCategory(), Math.abs(budget.getRemaining())));
            } else if (budget.getSpent() >= budget.getLimit() * 0.8) {
                alerts.add(String.format("ВНИМАНИЕ: Бюджет категории '%s' использован на 80%%",
                        budget.getCategory()));
            }
        }

        if (wallet.getBalance() < 0) {
            alerts.add("ВНИМАНИЕ: Отрицательный баланс!");
        } else if (wallet.getBalance() < 1000) {
            alerts.add("ВНИМАНИЕ: Низкий баланс!");
        }

        return alerts;
    }

    public boolean transfer(String toUsername, double amount) {
        if (!authService.isLoggedIn() || amount <= 0) {
            return false;
        }

        User fromUser = authService.getCurrentUser();
        User toUser = authService.getUsers().get(toUsername);

        if (toUser == null || fromUser.getWallet().getBalance() < amount) {
            return false;
        }

        addExpense("Перевод", amount, "Перевод пользователю: " + toUsername);

        Transaction income = new Transaction("Перевод", amount, TransactionType.INCOME,
                "Перевод от пользователя: " + fromUser.getUsername());
        toUser.getWallet().addTransaction(income);

        return true;
    }
}