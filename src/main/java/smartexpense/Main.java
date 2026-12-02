
package com.smartexpense;

import com.smartexpense.database.DatabaseConnection;
import com.smartexpense.model.Transaction;
import com.smartexpense.repository.TransactionRepository;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;


public class Main extends Application {

    private double totalIncome = 0;
    private double totalExpenses = 0;

    private double monthlyBudget = 0;
    private double monthlyExpenses = 0;

    private Label incomeLabel;
    private Label expenseLabel;
    private Label balanceLabel;

    private Label budgetLabel;
    private Label monthlyExpenseLabel;
    private Label remainingBudgetLabel;

    // Monthly report values
    private Label reportIncomeLabel;
    private Label reportExpensesLabel;
    private Label reportSavingsLabel;
    private Label reportMonthLabel;

    private ListView<String> transactionList;

    // Reused category section so it can refresh after transaction changes
    private VBox categorySection;
    private PieChart expensePieChart;
    private BarChart<String, Number> expenseBarChart;

    private List<Transaction> transactions = List.of();

    private final TransactionRepository repository =
            new TransactionRepository();

    @Override
    public void start(Stage stage) {

        // Initialize database
        try {

            DatabaseConnection.initializeDatabase();

        } catch (SQLException e) {

            showError(
                    "Database initialization failed: "
                            + e.getMessage()
            );

            return;
        }

        // Heading
        Label heading = new Label("Smart Expense Manager");

        heading.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Track your income, expenses and monthly budget"
        );

        // Dashboard labels
        incomeLabel = new Label("₹0.00");
        expenseLabel = new Label("₹0.00");
        balanceLabel = new Label("₹0.00");

        // Dashboard cards
        VBox incomeCard = createCard(
                "TOTAL INCOME",
                incomeLabel,
                "#E8F5E9"
        );

        VBox expenseCard = createCard(
                "TOTAL EXPENSES",
                expenseLabel,
                "#FFEBEE"
        );

        VBox balanceCard = createCard(
                "AVAILABLE BALANCE",
                balanceLabel,
                "#E3F2FD"
        );

        HBox dashboard = new HBox(
                15,
                incomeCard,
                expenseCard,
                balanceCard
        );

        dashboard.setAlignment(Pos.CENTER);

        // Monthly budget labels
        budgetLabel = new Label("₹0.00");

        monthlyExpenseLabel = new Label("₹0.00");

        remainingBudgetLabel = new Label("₹0.00");

        // Monthly budget cards
        VBox budgetCard = createCard(
                "MONTHLY BUDGET",
                budgetLabel,
                "#FFF3E0"
        );

        VBox monthlyExpenseCard = createCard(
                "MONTHLY EXPENSES",
                monthlyExpenseLabel,
                "#FCE4EC"
        );

        VBox remainingCard = createCard(
                "BUDGET REMAINING",
                remainingBudgetLabel,
                "#E0F2F1"
        );

        HBox budgetDashboard = new HBox(
                15,
                budgetCard,
                monthlyExpenseCard,
                remainingCard
        );

        budgetDashboard.setAlignment(Pos.CENTER);

        // Set monthly budget button
        Button setBudgetButton = new Button(
                "Set Monthly Budget"
        );

        setBudgetButton.setPrefWidth(200);

        setBudgetButton.setStyle(
                "-fx-background-color: #1565C0;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;"
        );

        setBudgetButton.setOnAction(
                event -> setMonthlyBudget()
        );

        HBox budgetButtonBox = new HBox(
                setBudgetButton
        );

        budgetButtonBox.setAlignment(Pos.CENTER);

        // Add Income button
        Button addIncomeButton = new Button("Add Income");

        addIncomeButton.setPrefWidth(150);

        addIncomeButton.setStyle(
                "-fx-background-color: #2E7D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;"
        );

        addIncomeButton.setOnAction(
                event -> addTransaction("Income")
        );

        // Add Expense button
        Button addExpenseButton = new Button("Add Expense");

        addExpenseButton.setPrefWidth(150);

        addExpenseButton.setStyle(
                "-fx-background-color: #C62828;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;"
        );

        addExpenseButton.setOnAction(
                event -> addTransaction("Expense")
        );

        HBox addButtons = new HBox(
                15,
                addIncomeButton,
                addExpenseButton
        );

        addButtons.setAlignment(Pos.CENTER);

        // Recent transactions
        Label recentHeading = new Label(
                "Recent Transactions"
        );

        recentHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        transactionList = new ListView<>();

        transactionList.setPrefHeight(180);

        // Edit button
        Button editButton = new Button("Edit Selected");

        editButton.setPrefWidth(150);

        editButton.setOnAction(
                event -> editSelectedTransaction()
        );

        // Delete button
        Button deleteButton = new Button("Delete Selected");

        deleteButton.setPrefWidth(150);

        deleteButton.setStyle(
                "-fx-background-color: #C62828;" +
                "-fx-text-fill: white;"
        );

        deleteButton.setOnAction(
                event -> deleteSelectedTransaction()
        );

        HBox transactionButtons = new HBox(
                15,
                editButton,
                deleteButton
        );

        transactionButtons.setAlignment(Pos.CENTER);

        VBox recentSection = new VBox(
                15,
                recentHeading,
                transactionList,
                transactionButtons
        );

        recentSection.setPadding(new Insets(20));

        recentSection.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        // Main layout
        categorySection = createCategoryExpenses();

        // Expense charts
        expensePieChart = new PieChart();
        expensePieChart.setTitle("Expense Distribution");
        expensePieChart.setLegendVisible(true);
        expensePieChart.setLabelsVisible(true);
        expensePieChart.setPrefHeight(350);

        CategoryAxis categoryAxis = new CategoryAxis();
        categoryAxis.setLabel("Expense Category");

        NumberAxis amountAxis = new NumberAxis();
        amountAxis.setLabel("Amount (₹)");
        amountAxis.setForceZeroInRange(true);

        expenseBarChart = new BarChart<>(categoryAxis, amountAxis);
        expenseBarChart.setTitle("Expenses by Category");
        expenseBarChart.setLegendVisible(false);
        expenseBarChart.setAnimated(false);
        expenseBarChart.setPrefHeight(350);

        VBox chartsSection = createExpenseChartsSection();
        VBox monthlyReportSection = createMonthlyReportSection();

        VBox root = new VBox(
        25,
        heading,
        subtitle,
        dashboard,
        budgetDashboard,
        budgetButtonBox,
        addButtons,
        categorySection,
        chartsSection,
        monthlyReportSection,
        recentSection
);

        root.setPadding(new Insets(30));

        root.setStyle(
                "-fx-background-color: #F4F6F9;"
        );

        // Scrollable dashboard
        ScrollPane scrollPane = new ScrollPane(root);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background: #F4F6F9;"
        );

        Scene scene = new Scene(
                scrollPane,
                950,
                750
        );

        stage.setTitle("Smart Expense Manager");

        stage.setScene(scene);

        stage.show();

        // Load existing transactions
        loadTransactions();
    }

    // Create dashboard card
    private VBox createCard(
            String title,
            Label amount,
            String backgroundColor) {

        Label cardTitle = new Label(title);

        cardTitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;"
        );

        amount.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;"
        );

        VBox card = new VBox(
                15,
                cardTitle,
                amount
        );

        card.setPadding(new Insets(20));

        card.setAlignment(Pos.CENTER_LEFT);

        card.setPrefWidth(250);

        card.setPrefHeight(120);

        card.setStyle(
                "-fx-background-color: " + backgroundColor + ";" +
                "-fx-background-radius: 10;"
        );

        return card;
    }

    // Set monthly budget
    private void setMonthlyBudget() {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Monthly Budget");

        dialog.setHeaderText(
                "Set your budget for "
                        + LocalDate.now().getMonth()
                        + " "
                        + LocalDate.now().getYear()
        );

        dialog.setContentText(
                "Enter monthly budget amount:"
        );

        dialog.showAndWait().ifPresent(input -> {

            try {

                double amount = Double.parseDouble(
                        input.trim()
                );

                if (!Double.isFinite(amount) || amount <= 0) {

                    showError(
                            "Budget must be greater than zero."
                    );

                    return;
                }

                String currentMonth =
                        LocalDate.now().toString()
                                .substring(0, 7);

                repository.saveMonthlyBudget(
                        currentMonth,
                        amount
                );

                loadTransactions();

                showInformation(
                        "Monthly budget saved successfully!"
                );

            } catch (NumberFormatException e) {

                showError(
                        "Please enter a valid budget amount."
                );

            } catch (SQLException e) {

                showError(
                        "Unable to save budget: "
                                + e.getMessage()
                );
            }
        });
    }

    // Add income or expense
    private void addTransaction(String type) {

        Dialog<Transaction> dialog = new Dialog<>();

        dialog.setTitle("Add " + type);

        dialog.setHeaderText(
                "Enter your " + type.toLowerCase() + " details"
        );

        ButtonType saveButton = new ButtonType(
                "Save",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField amountField = new TextField();

        amountField.setPromptText("Amount");

        ComboBox<String> categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(
                "Food",
                "Travel",
                "Shopping",
                "Education",
                "Salary",
                "Bills",
                "Other"
        );

        categoryBox.setPromptText("Select category");

        TextField descriptionField = new TextField();

        descriptionField.setPromptText("Description");

        DatePicker datePicker = new DatePicker(
                LocalDate.now()
        );

        GridPane grid = new GridPane();

        grid.setHgap(10);

        grid.setVgap(15);

        grid.setPadding(new Insets(20));

        grid.add(new Label("Amount:"), 0, 0);
        grid.add(amountField, 1, 0);

        grid.add(new Label("Category:"), 0, 1);
        grid.add(categoryBox, 1, 1);

        grid.add(new Label("Description:"), 0, 2);
        grid.add(descriptionField, 1, 2);

        grid.add(new Label("Date:"), 0, 3);
        grid.add(datePicker, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {

            if (button == saveButton) {

                try {

                    double amount = Double.parseDouble(
                            amountField.getText().trim()
                    );

                    if (!Double.isFinite(amount) || amount <= 0) {

                        showError(
                                "Amount must be greater than zero."
                        );

                        return null;
                    }

                    if (categoryBox.getValue() == null) {

                        showError(
                                "Please select a category."
                        );

                        return null;
                    }

                    if (datePicker.getValue() == null) {

                        showError(
                                "Please select a date."
                        );

                        return null;
                    }

                    return new Transaction(
                            0,
                            type,
                            amount,
                            categoryBox.getValue(),
                            descriptionField.getText(),
                            datePicker.getValue().toString()
                    );

                } catch (NumberFormatException e) {

                    showError(
                            "Please enter a valid amount."
                    );

                    return null;
                }
            }

            return null;
        });

        dialog.showAndWait().ifPresent(transaction -> {

            try {

                repository.addTransaction(transaction);

                loadTransactions();

                showInformation(
                        type + " saved successfully!"
                );

            } catch (SQLException e) {

                showError(
                        "Unable to save transaction: "
                                + e.getMessage()
                );
            }
        });
    }

    // Edit selected transaction
    private void editSelectedTransaction() {

        int selectedIndex =
                transactionList.getSelectionModel()
                        .getSelectedIndex();

        if (selectedIndex < 0 ||
                selectedIndex >= transactions.size()) {

            showError(
                    "Please select a transaction to edit."
            );

            return;
        }

        Transaction selectedTransaction =
                transactions.get(selectedIndex);

        Dialog<Transaction> dialog = new Dialog<>();

        dialog.setTitle("Edit Transaction");

        dialog.setHeaderText(
                "Update transaction details"
        );

        ButtonType updateButton = new ButtonType(
                "Update",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                updateButton,
                ButtonType.CANCEL
        );

        ComboBox<String> typeBox = new ComboBox<>();

        typeBox.getItems().addAll(
                "Income",
                "Expense"
        );

        typeBox.setValue(
                selectedTransaction.getType()
        );

        TextField amountField = new TextField(
                String.valueOf(
                        selectedTransaction.getAmount()
                )
        );

        ComboBox<String> categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(
                "Food",
                "Travel",
                "Shopping",
                "Education",
                "Salary",
                "Bills",
                "Other"
        );

        categoryBox.setValue(
                selectedTransaction.getCategory()
        );

        TextField descriptionField = new TextField(
                selectedTransaction.getDescription()
        );

        DatePicker datePicker = new DatePicker(
                LocalDate.parse(
                        selectedTransaction.getDate()
                )
        );

        GridPane grid = new GridPane();

        grid.setHgap(10);

        grid.setVgap(15);

        grid.setPadding(new Insets(20));

        grid.add(new Label("Type:"), 0, 0);
        grid.add(typeBox, 1, 0);

        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);

        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryBox, 1, 2);

        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionField, 1, 3);

        grid.add(new Label("Date:"), 0, 4);
        grid.add(datePicker, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {

            if (button == updateButton) {

                try {

                    double amount = Double.parseDouble(
                            amountField.getText().trim()
                    );

                    if (!Double.isFinite(amount) || amount <= 0) {

                        showError(
                                "Amount must be greater than zero."
                        );

                        return null;
                    }

                    if (typeBox.getValue() == null ||
                            categoryBox.getValue() == null ||
                            datePicker.getValue() == null) {

                        showError(
                                "Please complete all required fields."
                        );

                        return null;
                    }

                    return new Transaction(
                            selectedTransaction.getId(),
                            typeBox.getValue(),
                            amount,
                            categoryBox.getValue(),
                            descriptionField.getText(),
                            datePicker.getValue().toString()
                    );

                } catch (NumberFormatException e) {

                    showError(
                            "Please enter a valid amount."
                    );

                    return null;
                }
            }

            return null;
        });

        dialog.showAndWait().ifPresent(updatedTransaction -> {

            try {

                repository.updateTransaction(
                        updatedTransaction
                );

                loadTransactions();

                showInformation(
                        "Transaction updated successfully!"
                );

            } catch (SQLException e) {

                showError(
                        "Unable to update transaction: "
                                + e.getMessage()
                );
            }
        });
    }

    // Delete selected transaction
    private void deleteSelectedTransaction() {

        int selectedIndex =
                transactionList.getSelectionModel()
                        .getSelectedIndex();

        if (selectedIndex < 0 ||
                selectedIndex >= transactions.size()) {

            showError(
                    "Please select a transaction to delete."
            );

            return;
        }

        Transaction selectedTransaction =
                transactions.get(selectedIndex);

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Transaction");

        confirmation.setHeaderText(
                "Are you sure you want to delete this transaction?"
        );

        confirmation.setContentText(
                selectedTransaction.getType()
                        + " | ₹"
                        + String.format(
                                "%.2f",
                                selectedTransaction.getAmount()
                        )
                        + " | "
                        + selectedTransaction.getCategory()
        );

        ButtonType deleteButton = new ButtonType(
                "Delete",
                ButtonBar.ButtonData.OK_DONE
        );

        confirmation.getButtonTypes().setAll(
                deleteButton,
                ButtonType.CANCEL
        );

        confirmation.showAndWait().ifPresent(button -> {

            if (button == deleteButton) {

                try {

                    repository.deleteTransaction(
                            selectedTransaction.getId()
                    );

                    loadTransactions();

                    showInformation(
                            "Transaction deleted successfully!"
                    );

                } catch (SQLException e) {

                    showError(
                            "Unable to delete transaction: "
                                    + e.getMessage()
                    );
                }
            }
        });
    }

    // Load transactions and update budget
    private void loadTransactions() {

        try {

            transactions = repository.getAllTransactions();

            totalIncome = 0;

            totalExpenses = 0;

            // Calculate overall totals
            for (Transaction transaction : transactions) {

                if (transaction.getType().equals("Income")) {

                    totalIncome += transaction.getAmount();

                } else {

                    totalExpenses += transaction.getAmount();
                }
            }



            // Update main dashboard
            updateDashboard();

            // Current month
            String currentMonth =
                    LocalDate.now().toString()
                            .substring(0, 7);

            // Retrieve monthly budget
            monthlyBudget =
                    repository.getMonthlyBudget(currentMonth);

            // Retrieve current month's expenses
            monthlyExpenses =
                    repository.getMonthlyExpenses(currentMonth);

            // Update budget dashboard
            updateBudgetDashboard();
            updateMonthlyReport();

            // Update transaction history
            transactionList.setItems(
                    FXCollections.observableArrayList()
            );

           for (Transaction transaction : transactions) {

                String item = String.format(
                        "%s | ₹%.2f | %s | %s",
                        transaction.getType(),
                        transaction.getAmount(),
                        transaction.getCategory(),
                        transaction.getDate()
                );

                transactionList.getItems().add(item);
            }

            // Refresh category totals using the newly loaded transactions
            if (categorySection != null) {
                VBox updatedCategorySection = createCategoryExpenses();
                categorySection.getChildren().setAll(
                        updatedCategorySection.getChildren()
                );
            }

            updateExpenseCharts();

        } catch (SQLException e) {

            showError(
                    "Unable to load transactions: "
                            + e.getMessage()
            );
        }
    }

    // Calculate and display category-wise expenses
    private VBox createCategoryExpenses() {

        Label heading = new Label("Category-wise Expenses");

        heading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        VBox categoryBox = new VBox(10);

        Map<String, Double> categoryTotals =
                new HashMap<>();

        // Calculate expense totals by category
        for (Transaction transaction : transactions) {

            if (transaction.getType().equals("Expense")) {

                String category = transaction.getCategory();

                double amount = transaction.getAmount();

                categoryTotals.put(
                        category,
                        categoryTotals.getOrDefault(category, 0.0)
                                + amount
                );
            }
        }

        // Display category totals
        if (categoryTotals.isEmpty()) {

            categoryBox.getChildren().add(
                    new Label("No expenses recorded yet.")
            );

        } else {

            for (Map.Entry<String, Double> entry :
                    categoryTotals.entrySet()) {

                Label categoryLabel = new Label(
                        entry.getKey() + " : ₹"
                                + String.format(
                                        "%.2f",
                                        entry.getValue()
                                )
                );

                categoryLabel.setStyle(
                        "-fx-font-size: 14px;"
                );

                categoryBox.getChildren().add(
                        categoryLabel
                );
            }
        }

        VBox section = new VBox(
                15,
                heading,
                categoryBox
        );

        section.setPadding(new Insets(20));

        section.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        return section;
    }

    // Create the expense charts section
    private VBox createExpenseChartsSection() {

        Label heading = new Label("Expense Charts");

        heading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        HBox charts = new HBox(
                20,
                expensePieChart,
                expenseBarChart
        );

        charts.setAlignment(Pos.CENTER);
        HBox.setHgrow(expensePieChart, Priority.ALWAYS);
        HBox.setHgrow(expenseBarChart, Priority.ALWAYS);

        expensePieChart.setPrefWidth(450);
        expenseBarChart.setPrefWidth(450);

        VBox section = new VBox(
                15,
                heading,
                charts
        );

        section.setPadding(new Insets(20));

        section.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        return section;
    }

    // Refresh charts using expense transactions only
    private void updateExpenseCharts() {

        if (expensePieChart == null || expenseBarChart == null) {
            return;
        }

        Map<String, Double> categoryTotals = new java.util.TreeMap<>();

        for (Transaction transaction : transactions) {

            if ("Expense".equalsIgnoreCase(transaction.getType())) {

                String category = transaction.getCategory();

                if (category == null || category.isBlank()) {
                    category = "Uncategorized";
                }

                categoryTotals.merge(
                        category,
                        transaction.getAmount(),
                        Double::sum
                );
            }
        }

        // Pie chart
        PieChart.Data[] pieData = categoryTotals.entrySet()
                .stream()
                .map(entry -> new PieChart.Data(
                        entry.getKey() + " (₹"
                                + String.format("%.2f", entry.getValue())
                                + ")",
                        entry.getValue()
                ))
                .toArray(PieChart.Data[]::new);

        expensePieChart.setData(
                FXCollections.observableArrayList(pieData)
        );

        // Bar chart
        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Expenses");

        for (Map.Entry<String, Double> entry :
                categoryTotals.entrySet()) {

            series.getData().add(
                    new XYChart.Data<>(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }

        expenseBarChart.getData().setAll(series);

        if (categoryTotals.isEmpty()) {

            expensePieChart.setTitle(
                    "Expense Distribution (No expenses)"
            );

            expenseBarChart.setTitle(
                    "Expenses by Category (No expenses)"
            );

        } else {

            expensePieChart.setTitle("Expense Distribution");

            expenseBarChart.setTitle("Expenses by Category");
        }
    }


    // Create current-month report section
    private VBox createMonthlyReportSection() {

        Label heading = new Label("Monthly Expense Report");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        reportMonthLabel = new Label("Month: " + LocalDate.now().toString().substring(0, 7));
        reportIncomeLabel = new Label("Income: ₹0.00");
        reportExpensesLabel = new Label("Expenses: ₹0.00");
        reportSavingsLabel = new Label("Savings: ₹0.00");

        HBox values = new HBox(30,
                reportIncomeLabel,
                reportExpensesLabel,
                reportSavingsLabel);
        values.setAlignment(Pos.CENTER_LEFT);

        VBox section = new VBox(15, heading, reportMonthLabel, values);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        return section;
    }


    // Calculate current-month income, expenses, and savings
    private void updateMonthlyReport() {
        if (reportIncomeLabel == null) return;

        String month = LocalDate.now().toString().substring(0, 7);
        double monthIncome = 0;
        double monthExpenses = 0;

        for (Transaction transaction : transactions) {
            String date = transaction.getDate();
            if (date != null && date.startsWith(month)) {
                if ("Income".equalsIgnoreCase(transaction.getType())) {
                    monthIncome += transaction.getAmount();
                } else if ("Expense".equalsIgnoreCase(transaction.getType())) {
                    monthExpenses += transaction.getAmount();
                }
            }
        }

        reportMonthLabel.setText("Month: " + month);
        reportIncomeLabel.setText(String.format("Income: ₹%.2f", monthIncome));
        reportExpensesLabel.setText(String.format("Expenses: ₹%.2f", monthExpenses));
        reportSavingsLabel.setText(String.format("Savings: ₹%.2f", monthIncome - monthExpenses));
    }

    // Update overall dashboard
    private void updateDashboard() {

        double balance = totalIncome - totalExpenses;

        incomeLabel.setText(
                String.format("₹%.2f", totalIncome)
        );

        expenseLabel.setText(
                String.format("₹%.2f", totalExpenses)
        );

        balanceLabel.setText(
                String.format("₹%.2f", balance)
        );
    }

    // Update monthly budget dashboard
    private void updateBudgetDashboard() {

        double remainingBudget =
                monthlyBudget - monthlyExpenses;

        budgetLabel.setText(
                String.format("₹%.2f", monthlyBudget)
        );

        monthlyExpenseLabel.setText(
                String.format("₹%.2f", monthlyExpenses)
        );

        remainingBudgetLabel.setText(
                String.format("₹%.2f", remainingBudget)
        );

        // Change remaining budget color when exceeded
        if (remainingBudget < 0) {

            remainingBudgetLabel.setStyle(
                    "-fx-font-size: 24px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #C62828;"
            );

        } else {

            remainingBudgetLabel.setStyle(
                    "-fx-font-size: 24px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #2E7D32;"
            );
        }
    }

    // Error message
    private void showError(String message) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle("Error");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // Success message
    private void showInformation(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Success");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
