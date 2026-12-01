import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class OpenAccountController {

    @FXML private ComboBox<String> accountTypeCombo;
    @FXML private TextField depositField;
    @FXML private TextField employerNameField;
    @FXML private TextField employerAddressField;
    @FXML private Label messageLabel;

    private final AccountDAO accountDAO = new AccountDAO();

    @FXML
    public void initialize() {

        accountTypeCombo.getItems().addAll(
                "Savings Account",
                "Investment Account",
                "Cheque Account"
        );
    }

    @FXML
    public void handleOpenAccount() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        String accountType = accountTypeCombo.getValue();
        String depositText = depositField.getText().trim();

        if (accountType == null || depositText.isEmpty()) {
            messageLabel.setText(
                    "Please select an account and enter a deposit."
            );
            return;
        }

        try {

            double deposit = Double.parseDouble(depositText);

            if (!Double.isFinite(deposit) || deposit <= 0) {
                messageLabel.setText(
                        "Please enter a valid positive deposit."
                );
                return;
            }

            if (accountType.equals("Investment Account")
                    && deposit < 500) {

                messageLabel.setText(
                        "Investment accounts require at least BWP 500."
                );
                return;
            }

            String companyName = null;
            String companyAddress = null;
            String databaseAccountType;

            if (accountType.equals("Savings Account")) {
                databaseAccountType = "Savings";

            } else if (accountType.equals("Investment Account")) {
                databaseAccountType = "Investment";

            } else {
                databaseAccountType = "Cheque";
            }

            // Collect employer details for Cheque Accounts
            if (accountType.equals("Cheque Account")) {

                companyName = employerNameField.getText().trim();
                companyAddress = employerAddressField.getText().trim();

                if (companyName.isEmpty()
                        || companyAddress.isEmpty()) {

                    messageLabel.setText(
                            "Please enter your employer name and address."
                    );
                    return;
                }
            }

            // Save account using AccountDAO
            int accountNumber = accountDAO.openAccount(
                    customer.getCustomerID(),
                    databaseAccountType,
                    deposit,
                    "Gaborone Branch",
                    companyName,
                    companyAddress
            );

            // Update the current Java customer
            if (accountType.equals("Savings Account")) {

                customer.openSavingsAccount(
                        accountNumber,
                        deposit,
                        "Gaborone Branch"
                );

            } else if (accountType.equals("Investment Account")) {

                customer.openInvestmentAccount(
                        accountNumber,
                        deposit,
                        "Gaborone Branch"
                );

            } else {

                customer.openChequeAccount(
                        accountNumber,
                        deposit,
                        "Gaborone Branch",
                        companyName,
                        companyAddress
                );
            }

            messageLabel.setText(
                    "Account opened successfully! Account number: "
                            + accountNumber
            );

            // Clear fields
            depositField.clear();
            employerNameField.clear();
            employerAddressField.clear();
            accountTypeCombo.setValue(null);

        } catch (NumberFormatException e) {

            messageLabel.setText(
                    "Please enter a valid deposit amount."
            );

        } catch (IllegalArgumentException e) {

            messageLabel.setText(e.getMessage());

        } catch (Exception e) {

            messageLabel.setText(
                    "Could not open account. Please try again."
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