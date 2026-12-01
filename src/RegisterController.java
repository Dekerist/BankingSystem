import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField surnameField;
    @FXML private TextField addressField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void handleRegister() {

        String firstName = firstNameField.getText().trim();
        String surname = surnameField.getText().trim();
        String address = addressField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validate registration fields
        if (firstName.isEmpty() || surname.isEmpty()
                || address.isEmpty() || email.isEmpty()
                || phone.isEmpty() || username.isEmpty()
                || password.isEmpty()) {

            messageLabel.setText("Please complete all fields.");
            return;
        }

        try {

            // Check whether username already exists
            if (customerDAO.usernameExists(username)) {

                messageLabel.setText("Username already exists.");
                return;
            }

            // Register customer through CustomerDAO
            Customer newCustomer = customerDAO.registerCustomer(
                    firstName,
                    surname,
                    address,
                    email,
                    phone,
                    username,
                    password,
                    "1234"
            );

            if (newCustomer != null) {

                CustomerStore.addCustomer(newCustomer);

                messageLabel.setText("Registration successful!");

            } else {

                messageLabel.setText(
                        "Registration failed. Please try again."
                );
            }

        } catch (Exception e) {

            messageLabel.setText(
                    "Registration failed. Please try again."
            );

            e.printStackTrace();
        }
    }

    // Return to login screen
    @FXML
    private void handleBackToLogin() {

        try {

            BankingApp.showLogin();

        } catch (Exception e) {

            messageLabel.setText(
                    "Could not open login screen."
            );

            e.printStackTrace();
        }
    }
}