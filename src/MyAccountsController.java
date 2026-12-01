import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class MyAccountsController {

    @FXML private Label customerNameLabel;
    @FXML private VBox accountsContainer;
    @FXML private Label messageLabel;

    private final AccountDAO accountDAO = new AccountDAO();

    @FXML
    public void initialize() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("No customer is logged in.");
            return;
        }

        customerNameLabel.setText(
                "Customer: " + customer.getFirstName()
                + " " + customer.getSurname()
        );

        displayAccounts(customer);
    }

    private void displayAccounts(Customer customer) {

        accountsContainer.getChildren().clear();

        try {

            ArrayList<AccountDAO.AccountDetails> accounts =
                    accountDAO.getCustomerAccounts(
                            customer.getCustomerID()
                    );

            for (AccountDAO.AccountDetails account : accounts) {

                String accountType = account.getAccountType();

                VBox accountCard = new VBox(8);

                accountCard.setStyle(
                        "-fx-padding: 15;"
                        + "-fx-background-color: #172554;"
                        + "-fx-background-radius: 10;"
                );

                Label typeLabel = new Label(
                        accountType.toUpperCase() + " ACCOUNT"
                );

                typeLabel.setStyle(
                        "-fx-font-size: 18px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #38bdf8;"
                );

                Label numberLabel = new Label(
                        "Account Number: " + account.getAccountNumber()
                );

                Label balanceLabel = new Label(
                        String.format(
                                "Balance: BWP %.2f",
                                account.getBalance().doubleValue()
                        )
                );

                Label branchLabel = new Label(
                        "Branch: " + account.getBranch()
                );

                numberLabel.setStyle("-fx-text-fill: white;");
                balanceLabel.setStyle("-fx-text-fill: white;");
                branchLabel.setStyle("-fx-text-fill: white;");

                accountCard.getChildren().addAll(
                        typeLabel,
                        numberLabel,
                        balanceLabel,
                        branchLabel
                );

                if ("Cheque".equalsIgnoreCase(accountType)) {

                    Label companyLabel = new Label(
                            "Company: " + account.getCompanyName()
                    );

                    Label addressLabel = new Label(
                            "Company Address: "
                            + account.getCompanyAddress()
                    );

                    companyLabel.setStyle("-fx-text-fill: white;");
                    addressLabel.setStyle("-fx-text-fill: white;");

                    accountCard.getChildren().addAll(
                            companyLabel,
                            addressLabel
                    );
                }

                accountsContainer.getChildren().add(accountCard);
            }

            if (accounts.isEmpty()) {

                messageLabel.setText(
                        "You have not opened any accounts yet."
                );

            } else {

                messageLabel.setText("");
            }

        } catch (Exception e) {

            messageLabel.setText("Could not load your accounts.");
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