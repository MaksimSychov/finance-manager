package finance.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String category;
    private final double amount;
    private final TransactionType type;
    private final LocalDateTime date;
    private final String description;

    public Transaction(String category, double amount, TransactionType type, String description) {
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.date = LocalDateTime.now();
        this.description = description;
    }

    // Getters
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public LocalDateTime getDate() { return date; }
    public String getDescription() { return description; }
}