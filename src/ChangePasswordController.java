import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

public class ChangePasswordController {

    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void handleChangePassword() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword.isEmpty()
                || newPassword.isEmpty()
                || confirmPassword.isEmpty()) {

            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (newPassword.length() < 8) {
            messageLabel.setText(
                    "New password must contain at least 8 characters."
            );
            return;
        }

        if (newPassword.equals(currentPassword)) {
            messageLabel.setText(
                    "Your new password must be different."
            );
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            messageLabel.setText(
                    "The new passwords do not match."
            );
            return;
        }

        try {

            boolean changed = customerDAO.changeCustomerPassword(
                    customer.getCustomerID(),
                    currentPassword,
                    newPassword
            );

            if (changed) {

                messageLabel.setText(
                        "Password changed successfully!"
                );

                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();

            } else {

                messageLabel.setText(
                        "Incorrect current password."
                );
            }

        } catch (Exception e) {

            messageLabel.setText(
                    "Could not change password."
            );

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