import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TransactionHistoryController {

    @FXML private VBox transactionsContainer;
    @FXML private Label messageLabel;

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @FXML
    public void initialize() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        displayTransactions(customer);
    }

    private void displayTransactions(Customer customer) {

        transactionsContainer.getChildren().clear();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        try {

            ArrayList<TransactionDAO.TransactionHistoryEntry> transactions =
                    transactionDAO.getCustomerTransactionHistory(
                            customer.getCustomerID()
                    );

            for (TransactionDAO.TransactionHistoryEntry transaction
                    : transactions) {

                String transactionDate =
                        transaction.getTransactionDate().format(formatter);

                Label transactionLabel = new Label(
                        "Account Number: " + transaction.getAccountNumber()
                        + "\nTransaction ID: " + transaction.getTransactionID()
                        + "\nType: " + transaction.getTransactionType()
                        + "\nAmount: BWP "
                        + String.format("%.2f",
                                transaction.getAmount().doubleValue())
                        + "\nDate: " + transactionDate
                        + "\nStatus: " + transaction.getTransactionStatus()
                );

                transactionLabel.setStyle(
                        "-fx-text-fill: white;"
                        + "-fx-font-size: 14px;"
                        + "-fx-padding: 15;"
                        + "-fx-background-color: #1e293b;"
                        + "-fx-background-radius: 8;"
                );

                transactionLabel.setMaxWidth(Double.MAX_VALUE);

                transactionsContainer.getChildren().add(transactionLabel);
            }

            if (transactions.isEmpty()) {

                messageLabel.setText("No transactions available yet.");

            } else {

                messageLabel.setText(
                        "Transaction history loaded successfully."
                );
            }

        } catch (Exception e) {

            messageLabel.setText(
                    "Could not load transaction history."
            );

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