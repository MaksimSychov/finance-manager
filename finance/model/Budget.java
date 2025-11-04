package finance.model;

import java.io.Serial;
import java.io.Serializable;

public class Budget implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String category;
    private final double limit;
    private double spent;

    public Budget(String category, double limit) {
        this.category = category;
        this.limit = limit;
        this.spent = 0.0;
    }

    // Getters and Setters
    public String getCategory() { return category; }
    public double getLimit() { return limit; }
    public double getSpent() { return spent; }
    public void setSpent(double spent) { this.spent = spent; }

    public double getRemaining() {
        return limit - spent;
    }

    public boolean isExceeded() {
        return spent > limit;
    }

    public void addExpense(double amount) {
        this.spent += amount;
    }
}