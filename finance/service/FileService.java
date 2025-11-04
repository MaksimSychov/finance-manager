package finance.service;

import finance.model.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FileService {
    private static final String DATA_DIR = "data/";
    private static final String USER_FILE = DATA_DIR + "users.dat";
    private static final String WALLET_PREFIX = DATA_DIR + "wallet_";

    private static final int DATE_WIDTH = 12;
    private static final int TIME_WIDTH = 10;
    private static final int CATEGORY_WIDTH = 25;
    private static final int TYPE_WIDTH = 8;
    private static final int AMOUNT_WIDTH = 25;
    private static final int DESC_WIDTH = 30;

    public FileService() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            if (!created) {
                System.out.println("Не удалось создать директорию для данных");
            }
        }
    }

    public void saveUsers(Map<String, User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            Map<String, String> userCredentials = new HashMap<>();
            for (User user : users.values()) {
                userCredentials.put(user.getUsername(), user.getPassword());
            }
            oos.writeObject(userCredentials);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении пользователей: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, String> loadUsers() {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Map<String, String> users = (Map<String, String>) ois.readObject();
            System.out.println("Пользователи успешно загружены");
            return users;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке пользователей: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public void saveWallet(User user) {
        if (user == null) return;

        String filename = WALLET_PREFIX + user.getUsername() + ".dat";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(user.getWallet());
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении кошелька пользователя " + user.getUsername() + ": " + e.getMessage());
        }
    }

    public Wallet loadWallet(String username) {
        String filename = WALLET_PREFIX + username + ".dat";
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Файл кошелька не найден, создается новый кошелек для " + username);
            return new Wallet();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();

            if (obj instanceof Wallet wallet) {
                System.out.println("Кошелек пользователя " + username + " успешно загружен");
                return wallet;
            } else {
                System.out.println("Неверный формат файла кошелька. Создается новый.");
                return new Wallet();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке кошелька пользователя " + username + ": " + e.getMessage());
            return new Wallet();
        }
    }

    public void exportToCSV(User user, String filename) {
        if (user == null || user.getWallet() == null) {
            System.out.println("Ошибка: пользователь или кошелек не найден");
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            List<Transaction> transactions = user.getWallet().getTransactions();
            transactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

            writer.println("ОТЧЕТ ПО ТРАНЗАКЦИЯМ");
            writer.println("=".repeat(120));
            writer.println();

            writer.printf("%-" + DATE_WIDTH + "s %-" + TIME_WIDTH + "s %-" + CATEGORY_WIDTH + "s %-" + TYPE_WIDTH + "s %-" + AMOUNT_WIDTH + "s %s%n",
                    "Дата", "Время", "Категория", "Тип", "Сумма", "Описание");

            writer.println(generateSeparatorLine());

            for (Transaction transaction : transactions) {
                String type = transaction.getType() == TransactionType.INCOME ? "Доход" : "Расход";
                String sign = transaction.getType() == TransactionType.INCOME ? "+" : "-";

                String date = transaction.getDate().format(dateFormatter);
                String time = transaction.getDate().format(timeFormatter);

                String amount = sign + formatAmountExactly(transaction.getAmount());

                List<String> categoryLines = wrapText(transaction.getCategory(), CATEGORY_WIDTH);
                List<String> amountLines = wrapText(amount, AMOUNT_WIDTH);
                List<String> descLines = wrapText(transaction.getDescription(), DESC_WIDTH);

                int maxLines = Math.max(categoryLines.size(), Math.max(amountLines.size(), descLines.size()));

                for (int i = 0; i < maxLines; i++) {
                    String currentDate = (i == 0) ? date : "";
                    String currentTime = (i == 0) ? time : "";
                    String currentType = (i == 0) ? type : "";

                    String currentCategory = (i < categoryLines.size()) ?
                            padRight(categoryLines.get(i), CATEGORY_WIDTH) : " ".repeat(CATEGORY_WIDTH);
                    String currentAmount = (i < amountLines.size()) ?
                            padRight(amountLines.get(i), AMOUNT_WIDTH) : " ".repeat(AMOUNT_WIDTH);
                    String currentDesc = (i < descLines.size()) ? descLines.get(i) : "";

                    writer.printf("%-" + DATE_WIDTH + "s %-" + TIME_WIDTH + "s %s %-" + TYPE_WIDTH + "s %s %s%n",
                            currentDate, currentTime, currentCategory, currentType, currentAmount, currentDesc);
                }

                writer.println(generateSeparatorLine());
            }

            System.out.println("Данные экспортированы в файл: " + filename);

        } catch (IOException e) {
            System.out.println("Ошибка при экспорте: " + e.getMessage());
        }
    }

    private String generateSeparatorLine() {
        return "-".repeat(DATE_WIDTH) + " " +
                "-".repeat(TIME_WIDTH) + " " +
                "-".repeat(CATEGORY_WIDTH) + " " +
                "-".repeat(TYPE_WIDTH) + " " +
                "-".repeat(AMOUNT_WIDTH) + " " +
                "-".repeat(DESC_WIDTH);
    }

    private String formatAmountExactly(double amount) {
        try {
            java.math.BigDecimal bd = java.math.BigDecimal.valueOf(amount);

            if (bd.stripTrailingZeros().scale() <= 0) {
                return bd.toBigInteger().toString();
            } else {
                return bd.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
            }
        } catch (Exception e) {
            return String.valueOf(amount);
        }
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }

        String cleanText = text.trim();

        if (cleanText.length() <= maxWidth) {
            lines.add(cleanText);
            return lines;
        }

        int start = 0;
        while (start < cleanText.length()) {
            int end = Math.min(start + maxWidth, cleanText.length());
            lines.add(cleanText.substring(start, end));
            start = end;
        }

        return lines;
    }

    private String padRight(String s, int length) {
        if (s == null) s = "";
        if (s.length() > length) {
            return s.substring(0, length);
        }
        return String.format("%-" + length + "s", s);
    }
}