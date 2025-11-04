package CLI;

import finance.service.*;
import finance.model.*;
import java.util.*;
import java.text.DecimalFormat;

public class Main {
    private final AuthService authService;
    private final WalletService walletService;
    private final BudgetService budgetService;
    private final FileService fileService;
    private final Scanner scanner;
    private boolean running;
    private final DecimalFormat df;

    // Константы для ширины колонок
    private static final int DATE_WIDTH = 16;
    private static final int CATEGORY_WIDTH = 20;
    private static final int AMOUNT_WIDTH = 15;
    private static final int TYPE_WIDTH = 8;
    private static final int DESC_WIDTH = 30;

    public Main() {
        this.authService = new AuthService();
        this.walletService = new WalletService(authService);
        this.budgetService = new BudgetService(authService);
        this.fileService = new FileService();
        this.scanner = new Scanner(System.in);
        this.running = true;
        this.df = new DecimalFormat("#,##0.00");

        loadData();
    }

    private void loadData() {
        System.out.println("Загрузка данных...");
        Map<String, String> userCredentials = fileService.loadUsers();
        for (Map.Entry<String, String> entry : userCredentials.entrySet()) {
            authService.register(entry.getKey(), entry.getValue());
            User user = authService.getUsers().get(entry.getKey());
            Wallet wallet = fileService.loadWallet(entry.getKey());
            user.setWallet(wallet);
        }
        System.out.println("Данные загружены успешно");
    }

    private void saveAllData() {
        System.out.print("Сохранение данных... ");

        fileService.saveUsers(authService.getUsers());

        for (User user : authService.getUsers().values()) {
            fileService.saveWallet(user);
        }

        System.out.println("готово");
    }

    public void run() {
        System.out.println("=== Система управления личными финансами ===");

        while (running) {
            if (!authService.isLoggedIn()) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }

        saveAllData();
        System.out.println("До свидания!");
    }

    private void showAuthMenu() {
        System.out.println("\n=== Меню авторизации ===");
        System.out.println("1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.println("3. Выйти из приложения");
        System.out.println("4. Помощь");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                login();
                break;
            case "2":
                register();
                break;
            case "3":
                running = false;
                break;
            case "4":
                showAuthHelp();
                break;
            default:
                System.out.println("Неверный выбор. Попробуйте снова.");
        }
    }

    private void showAuthHelp() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("СПРАВКА ПО АВТОРИЗАЦИИ");
        System.out.println("=".repeat(40));

        System.out.println("\nКОМАНДЫ АВТОРИЗАЦИИ:");
        System.out.println("- Войти - вход в существующий аккаунт");
        System.out.println("- Зарегистрироваться - создание нового аккаунта");
        System.out.println("- Выйти из приложения - завершение работы программы");
        System.out.println("- Помощь - показать эту справку");

        System.out.println("\nПРИМЕРЫ:");
        System.out.println("+----------------------+---------------------+");
        System.out.println("| Действие             | Пример ввода        |");
        System.out.println("+----------------------+---------------------+");
        System.out.println("| Регистрация          | Логин: maksim123    |");
        System.out.println("|                      | Пароль: *******     |");
        System.out.println("+----------------------+---------------------+");
        System.out.println("| Вход                 | Логин: maksim123    |");
        System.out.println("|                      | Пароль: *******     |");
        System.out.println("+----------------------+---------------------+");

        System.out.println("\nВАЖНО:");
        System.out.println("- Каждый пользователь имеет свой кошелек");
        System.out.println("- Данные автоматически сохраняются при выходе");
        System.out.println("- Можно создавать несколько пользователей");

        System.out.println("\n" + "=".repeat(40));
        System.out.println("Нажмите Enter для возврата...");
        scanner.nextLine();
    }

    private void showMainMenu() {
        System.out.println("\n=== Главное меню ===");
        System.out.println("Текущий пользователь: " + authService.getCurrentUser().getUsername());
        System.out.println("Баланс: " + df.format(authService.getCurrentUser().getWallet().getBalance()));

        List<String> alerts = walletService.checkAlerts();
        if (!alerts.isEmpty()) {
            System.out.println("\n--- ОПОВЕЩЕНИЯ ---");
            for (String alert : alerts) {
                System.out.println("! " + alert);
            }
        }

        System.out.println("\n" + "=".repeat(40));
        System.out.println("ДОСТУПНЫЕ КОМАНДЫ:");
        System.out.println("=".repeat(40));
        System.out.println("1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Установить бюджет");
        System.out.println("4. Показать статистику");
        System.out.println("5. Показать транзакции");
        System.out.println("6. Перевод другому пользователю");
        System.out.println("7. Экспорт в CSV");
        System.out.println("8. Выйти из аккаунта");
        System.out.println("9. Выйти из приложения");
        System.out.println("0. Помощь (справка по командам)");
        System.out.println("=".repeat(40));
        System.out.print("Выберите действие (0-9): ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "0":
                showHelp();
                break;
            case "1":
                addIncome();
                break;
            case "2":
                addExpense();
                break;
            case "3":
                setBudget();
                break;
            case "4":
                showStatistics();
                break;
            case "5":
                showTransactions();
                break;
            case "6":
                transferMoney();
                break;
            case "7":
                exportToCSV();
                break;
            case "8":
                saveAllData();
                authService.logout();
                break;
            case "9":
                running = false;
                break;
            default:
                System.out.println("Неверный выбор. Введите число от 0 до 9.");
                System.out.println("Используйте команду '0' для просмотра справки.");
        }
    }

    private void login() {
        System.out.print("Введите логин: ");
        String username = scanner.nextLine();
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        if (authService.login(username, password)) {
            System.out.println("Успешный вход! Добро пожаловать, " + username);
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private void register() {
        System.out.print("Введите логин: ");
        String username = scanner.nextLine();
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        if (authService.register(username, password)) {
            System.out.println("Регистрация успешна! Теперь вы можете войти.");
        } else {
            System.out.println("Ошибка регистрации. Возможно, пользователь уже существует.");
        }
    }

    private void addIncome() {
        System.out.print("Введите категорию дохода: ");
        String category = scanner.nextLine();

        if (category.trim().isEmpty()) {
            System.out.println("Ошибка: категория не может быть пустой");
            return;
        }

        System.out.print("Введите сумму: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("Ошибка: сумма должна быть положительным числом");
                return;
            }

            System.out.print("Введите описание: ");
            String description = scanner.nextLine();

            if (walletService.addIncome(category, amount, description)) {
                System.out.println("Доход успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении дохода. Проверьте введенные данные.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: неверный формат суммы. Используйте числа, например: 1500 или 123.45");
        }
    }

    private void addExpense() {
        System.out.print("Введите категорию расхода: ");
        String category = scanner.nextLine();

        if (category.trim().isEmpty()) {
            System.out.println("Ошибка: категория не может быть пустой");
            return;
        }

        System.out.print("Введите сумму: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("Ошибка: сумма должна быть положительным числом");
                return;
            }

            System.out.print("Введите описание: ");
            String description = scanner.nextLine();

            if (walletService.addExpense(category, amount, description)) {
                System.out.println("Расход успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении расхода. Проверьте введенные данные.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: неверный формат суммы. Используйте числа, например: 1500 или 123.45");
        }
    }

    private void setBudget() {
        System.out.print("Введите категорию для бюджета: ");
        String category = scanner.nextLine();
        System.out.print("Введите лимит бюджета: ");

        try {
            double limit = Double.parseDouble(scanner.nextLine());
            if (limit <= 0) {
                System.out.println("Лимит должен быть положительным.");
                return;
            }

            if (budgetService.setBudget(category, limit)) {
                System.out.println("Бюджет успешно установлен!");
            } else {
                System.out.println("Ошибка при установке бюджета.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат лимита.");
        }
    }

    private void showStatistics() {
        User user = authService.getCurrentUser();
        if (user == null) {
            System.out.println("Ошибка: пользователь не авторизован");
            return;
        }

        Wallet wallet = user.getWallet();

        System.out.println("\n=== ФИНАНСОВАЯ СТАТИСТИКА ===");
        System.out.println("Общий доход: " + df.format(walletService.getTotalIncome()));
        System.out.println("Общие расходы: " + df.format(walletService.getTotalExpenses()));
        System.out.println("Текущий баланс: " + df.format(wallet.getBalance()));

        System.out.println("\n--- Доходы по категориям ---");
        Map<String, Double> incomeByCategory = walletService.getIncomeByCategory();
        if (incomeByCategory.isEmpty()) {
            System.out.println("Нет данных о доходах");
        } else {
            for (Map.Entry<String, Double> entry : incomeByCategory.entrySet()) {
                System.out.printf("%s: %s\n", entry.getKey(), df.format(entry.getValue()));
            }
        }

        System.out.println("\n--- Расходы по категориям ---");
        Map<String, Double> expensesByCategory = walletService.getExpensesByCategory();
        if (expensesByCategory.isEmpty()) {
            System.out.println("Нет данных о расходах");
        } else {
            for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                System.out.printf("%s: %s\n", entry.getKey(), df.format(entry.getValue()));
            }
        }

        System.out.println("\n--- Бюджеты по категориям ---");
        if (wallet.getBudgets().isEmpty()) {
            System.out.println("Бюджеты не установлены");
        } else {
            for (Budget budget : wallet.getBudgets().values()) {
                String status = budget.isExceeded() ? "ПРЕВЫШЕН" : "В норме";
                System.out.printf("%s: Лимит %s, Потрачено %s, Осталось %s [%s]\n",
                        budget.getCategory(),
                        df.format(budget.getLimit()),
                        df.format(budget.getSpent()),
                        df.format(budget.getRemaining()),
                        status);
            }
        }
    }

    private void showTransactions() {
        User user = authService.getCurrentUser();
        if (user == null) {
            System.out.println("Ошибка: пользователь не авторизован");
            return;
        }

        List<Transaction> transactions = user.getWallet().getTransactions();

        System.out.println("\n=== ПОСЛЕДНИЕ ТРАНЗАКЦИИ ===");
        if (transactions.isEmpty()) {
            System.out.println("Транзакций нет");
            return;
        }

        transactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

        printTableRow(
                "Дата и время",
                "Категория",
                "Сумма",
                "Тип",
                "Описание"
        );

        printSeparator();

        for (Transaction transaction : transactions) {
            String type = transaction.getType() == TransactionType.INCOME ? "Доход" : "Расход";
            String sign = transaction.getType() == TransactionType.INCOME ? "+" : "-";

            String dateTime = transaction.getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));

            String amount = sign + String.format("%.2f", transaction.getAmount());

            printTableRow(
                    dateTime,
                    transaction.getCategory(),
                    amount,
                    type,
                    transaction.getDescription()
            );
        }
    }

    private void printTableRow(String date, String category, String amount, String type, String description) {
        List<String> dateLines = splitText(date, DATE_WIDTH);
        List<String> categoryLines = splitText(category, CATEGORY_WIDTH);
        List<String> amountLines = splitText(amount, AMOUNT_WIDTH);
        List<String> typeLines = splitText(type, TYPE_WIDTH);
        List<String> descLines = splitText(description, DESC_WIDTH);

        int maxLines = Math.max(Math.max(dateLines.size(), categoryLines.size()),
                Math.max(amountLines.size(), Math.max(typeLines.size(), descLines.size())));

        for (int i = 0; i < maxLines; i++) {
            String datePart = (i < dateLines.size()) ? padRight(dateLines.get(i), DATE_WIDTH) : padRight("", DATE_WIDTH);
            String categoryPart = (i < categoryLines.size()) ? padRight(categoryLines.get(i), CATEGORY_WIDTH) : padRight("", CATEGORY_WIDTH);
            String amountPart = (i < amountLines.size()) ? padRight(amountLines.get(i), AMOUNT_WIDTH) : padRight("", AMOUNT_WIDTH);
            String typePart = (i < typeLines.size()) ? padRight(typeLines.get(i), TYPE_WIDTH) : padRight("", TYPE_WIDTH);
            String descPart = (i < descLines.size()) ? descLines.get(i) : "";

            System.out.println(datePart + " " + categoryPart + " " + amountPart + " " + typePart + " " + descPart);
        }
    }

    private List<String> splitText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null) {
            lines.add("");
            return lines;
        }

        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (word.length() > maxWidth) {
                if (!currentLine.isEmpty()) {
                    lines.add(currentLine.toString().trim());
                    currentLine = new StringBuilder();
                }
                for (int i = 0; i < word.length(); i += maxWidth) {
                    int end = Math.min(i + maxWidth, word.length());
                    lines.add(word.substring(i, end));
                }
            } else {
                if (currentLine.length() + word.length() + 1 <= maxWidth) {
                    if (!currentLine.isEmpty()) {
                        currentLine.append(" ");
                    }
                    currentLine.append(word);
                } else {
                    if (!currentLine.isEmpty()) {
                        lines.add(currentLine.toString());
                    }
                    currentLine = new StringBuilder(word);
                }
            }
        }

        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        return lines;
    }

    private String padRight(String s, int length) {
        if (s == null) s = "";
        if (s.length() >= length) {
            return s.substring(0, length);
        }
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private void printSeparator() {
        String separator = "-".repeat(DATE_WIDTH) + " " +
                "-".repeat(CATEGORY_WIDTH) + " " +
                "-".repeat(AMOUNT_WIDTH) + " " +
                "-".repeat(TYPE_WIDTH) + " " +
                "-".repeat(DESC_WIDTH);
        System.out.println(separator);
    }

    private void transferMoney() {
        System.out.print("Введите логин получателя: ");
        String toUsername = scanner.nextLine();
        System.out.print("Введите сумму перевода: ");

        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("Сумма должна быть положительной.");
                return;
            }

            if (walletService.transfer(toUsername, amount)) {
                System.out.println("Перевод успешно выполнен!");
            } else {
                System.out.println("Ошибка при переводе. Проверьте логин получателя и баланс.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат суммы.");
        }
    }

    private void exportToCSV() {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: пользователь не авторизован");
            return;
        }

        System.out.print("Введите имя файла для экспорта (например: transactions.csv): ");
        String filename = scanner.nextLine();

        if (filename.trim().isEmpty()) {
            System.out.println("Имя файла не может быть пустым");
            return;
        }

        fileService.exportToCSV(authService.getCurrentUser(), filename);
    }

    private void showHelp() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("СПРАВКА ПО КОМАНДАМ СИСТЕМЫ УПРАВЛЕНИЯ ФИНАНСАМИ");
        System.out.println("=".repeat(60));

        System.out.println("\nОСНОВНЫЕ КОМАНДЫ:");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("| №   | Команда                        | Описание                                |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  1  | Добавить доход                 | Запись нового дохода с указанием        |");
        System.out.println("|     |                                | категории, суммы и описания             |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  2  | Добавить расход                | Запись нового расхода с указанием       |");
        System.out.println("|     |                                | категории, суммы и описания             |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  3  | Установить бюджет              | Установка лимита расходов для категории |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  4  | Показать статистику            | Обзор финансов: доходы, расходы, баланс,|");
        System.out.println("|     |                                | бюджеты по категориям                   |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  5  | Показать транзакции            | История всех операций                   |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  6  | Перевод пользователю           | Перевод средств другому пользователю    |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  7  | Экспорт в CSV                  | Выгрузка всех данных в файл             |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  8  | Выйти из аккаунта              | Смена пользователя системы              |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  9  | Выйти из приложения            | Сохранение данных и завершение работы   |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");
        System.out.println("|  0  | Помощь                         | Показать эту справку                    |");
        System.out.println("+-----+--------------------------------+-----------------------------------------+");

        System.out.println("\nПРИМЕРЫ ИСПОЛЬЗОВАНИЯ:");
        System.out.println("+----------------------+---------------------------------------------------+");
        System.out.println("| Команда              | Пример ввода                                      |");
        System.out.println("+----------------------+---------------------------------------------------+");
        System.out.println("| Добавить доход       | Категория: Зарплата                               |");
        System.out.println("|                      | Сумма: 50000                                      |");
        System.out.println("|                      | Описание: Основная зарплата за октябрь            |");
        System.out.println("+----------------------+---------------------------------------------------+");
        System.out.println("| Добавить расход      | Категория: Продукты                               |");
        System.out.println("|                      | Сумма: 3500                                       |");
        System.out.println("|                      | Описание: Покупки в супермаркете                  |");
        System.out.println("+----------------------+---------------------------------------------------+");
        System.out.println("| Установить бюджет    | Категория: Развлечения                            |");
        System.out.println("|                      | Лимит: 5000                                       |");
        System.out.println("+----------------------+---------------------------------------------------+");
        System.out.println("| Перевод пользователю | Логин получателя: friend123                       |");
        System.out.println("|                      | Сумма: 1000                                       |");
        System.out.println("+----------------------+---------------------------------------------------+");

        System.out.println("\nВАЛИДАЦИЯ ДАННЫХ:");
        System.out.println("- Сумма должна быть положительным числом");
        System.out.println("- Категория не может быть пустой");
        System.out.println("- При переводе проверяется существование получателя");
        System.out.println("- При переводе проверяется достаточность средств");
        System.out.println("- При превышении бюджета выводятся предупреждения");

        System.out.println("\nОПОВЕЩЕНИЯ СИСТЕМЫ:");
        System.out.println("- Превышение бюджета по категории");
        System.out.println("- Использовано 80% бюджета");
        System.out.println("- Расходы превышают доходы");
        System.out.println("- Низкий баланс");
        System.out.println("- Отрицательный баланс");

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Нажмите Enter для возврата в главное меню...");
        scanner.nextLine();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }
}