import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;

public class WithdrawController {

    @FXML private ComboBox<String> accountCombo;
    @FXML private TextField amountField;
    @FXML private Label messageLabel;

    private ArrayList<Account> customerAccounts;

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @FXML
    public void initialize() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        customerAccounts = customer.getAccounts();

        refreshAccounts();
    }

    private void refreshAccounts() {

        accountCombo.getItems().clear();

        for (Account account : customerAccounts) {

            String accountType;

            if (account instanceof SavingsAccount) {
                accountType = "Savings Account";

            } else if (account instanceof InvestmentAccount) {
                accountType = "Investment Account";

            } else if (account instanceof ChequeAccount) {
                accountType = "Cheque Account";

            } else {
                accountType = "Bank Account";
            }

            accountCombo.getItems().add(
                    accountType + " - Account " +
                    account.getAccountNumber()
            );
        }
    }

    @FXML
    public void handleWithdraw() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        int selectedIndex = accountCombo.getSelectionModel()
                                        .getSelectedIndex();

        if (selectedIndex < 0) {
            messageLabel.setText("Please select an account.");
            return;
        }

        String amountText = amountField.getText().trim();

        if (amountText.isEmpty()) {
            messageLabel.setText(
                    "Please enter a withdrawal amount."
            );
            return;
        }

        try {

            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                messageLabel.setText(
                        "Enter a valid positive withdrawal amount."
                );
                return;
            }

            Account selectedAccount =
                    customerAccounts.get(selectedIndex);

            if (selectedAccount instanceof SavingsAccount) {
                messageLabel.setText(
                        "Withdrawals are not allowed on Savings Accounts."
                );
                return;
            }

            BigDecimal newBalance = transactionDAO.performTransaction(
                    customer.getCustomerID(),
                    selectedAccount.getAccountNumber(),
                    amount,
                    "Withdrawal"
            );

            // Synchronise the Java account with the database balance.
            double difference =
                    selectedAccount.getBalance() - newBalance.doubleValue();

            if (difference > 0) {
                selectedAccount.withdraw(difference);
            }

            messageLabel.setText(
                    String.format(
                            "Withdrawal successful! New balance: BWP %.2f",
                            newBalance
                    )
            );

            amountField.clear();

            refreshAccounts();

            accountCombo.getSelectionModel().select(selectedIndex);

        } catch (NumberFormatException e) {

            messageLabel.setText(
                    "Please enter a valid number."
            );

        } catch (SQLException e) {

            if (e.getMessage() != null
                    && e.getMessage().contains("Insufficient funds")) {

                messageLabel.setText("Insufficient funds.");

            } else if (e.getMessage() != null
                    && e.getMessage().contains("Savings accounts")) {

                messageLabel.setText(
                        "Withdrawals are not allowed on Savings Accounts."
                );

            } else {

                messageLabel.setText(
                        "Withdrawal failed. Please try again."
                );
            }

            e.printStackTrace();
        }
    }

    @FXML
    public void handleBack() {

        try {
            BankingApp.showDashboard();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}