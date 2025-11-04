package finance.service;

import finance.model.Budget;
import finance.model.User;

public class BudgetService {
    private final AuthService authService;

    public BudgetService(AuthService authService) {
        this.authService = authService;
    }

    public boolean setBudget(String category, double limit) {
        if (!authService.isLoggedIn() || limit <= 0) {
            return false;
        }

        User user = authService.getCurrentUser();
        Budget budget = new Budget(category, limit);
        user.getWallet().addBudget(budget);
        user.getWallet().updateBudgetSpent();
        return true;
    }
}