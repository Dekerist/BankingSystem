import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

public class ChangePinController {

    @FXML private PasswordField currentPinField;
    @FXML private PasswordField newPinField;
    @FXML private PasswordField confirmPinField;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void handleChangePin() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        String currentPin = currentPinField.getText();
        String newPin = newPinField.getText();
        String confirmPin = confirmPinField.getText();

        if (currentPin.isEmpty() || newPin.isEmpty()
                || confirmPin.isEmpty()) {

            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!newPin.matches("[0-9]{4}")) {

            messageLabel.setText(
                    "Your new PIN must contain exactly 4 digits."
            );

            return;
        }

        if (!newPin.equals(confirmPin)) {

            messageLabel.setText(
                    "The new PINs do not match."
            );

            return;
        }

        if (newPin.equals(currentPin)) {

            messageLabel.setText(
                    "Your new PIN must be different from your current PIN."
            );

            return;
        }

        try {

            boolean changed = customerDAO.changeCustomerPin(
                    customer.getCustomerID(),
                    currentPin,
                    newPin
            );

            if (changed) {

                boolean updated = customer.changePin(
                        currentPin,
                        newPin
                );

                if (updated) {

                    messageLabel.setText(
                            "PIN changed successfully!"
                    );

                    currentPinField.clear();
                    newPinField.clear();
                    confirmPinField.clear();

                } else {

                    messageLabel.setText(
                            "Database updated, but please log in again."
                    );
                }

            } else {

                messageLabel.setText(
                        "Incorrect current PIN or PIN could not be changed."
                );
            }

        } catch (Exception e) {

            messageLabel.setText("Could not change PIN.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {

        try {
            BankingApp.showDashboard();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}