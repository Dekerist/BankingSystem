import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    public void initialize() {

        if (CustomerStore.currentCustomer != null) {

            welcomeLabel.setText(
                "Welcome, " +
                CustomerStore.currentCustomer.getFirstName() + "!"
            );
        }
    }

    @FXML
    public void handleProfile() {
        try {
            BankingApp.showProfile();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleOpenAccount() {
        try {
            BankingApp.showOpenAccount();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleMyAccounts() {
        try {
            BankingApp.showMyAccounts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDeposit() {
        try {
            BankingApp.showDeposit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleWithdraw() {
        try {
            BankingApp.showWithdraw();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleTransactionHistory() {
        try {
            BankingApp.showTransactionHistory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleChangePin() {
        try {
            BankingApp.showChangePin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleChangePassword() {
        try {
            BankingApp.showChangePassword();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleMonthlyInterest() {

        if (CustomerStore.currentCustomer == null) {

            showMessage(
                Alert.AlertType.ERROR,
                "Monthly Interest",
                "Please log in first."
            );

            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Monthly Interest");
        confirmation.setHeaderText("Apply Monthly Interest?");

        confirmation.setContentText(
            "Interest will be applied to your eligible " +
            "Savings and Investment accounts."
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            int customerID =
                    CustomerStore.currentCustomer.getCustomerID();

            String report =
                    MonthlyInterestService.applyMonthlyInterest(customerID);

            showMessage(
                Alert.AlertType.INFORMATION,
                "Monthly Interest Results",
                report
            );
        }
    }

    private void showMessage(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    @FXML
    public void handleLogout() {
        try {

            CustomerStore.currentCustomer = null;

            BankingApp.showLogin();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}