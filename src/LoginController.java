import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleLogin() {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText(
                    "Please enter your username and password."
            );
            return;
        }

        String customerSQL =
                "SELECT CustomerID, FirstName, Surname, Address, "
                + "Email, Phone, Username, Password, PIN "
                + "FROM Customers "
                + "WHERE Username = ? AND Password = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection == null) {
                messageLabel.setText("Database connection failed.");
                return;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(customerSQL)) {

                statement.setString(1, username);
                statement.setString(2, password);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        messageLabel.setText(
                                "Invalid username or password."
                        );
                        return;
                    }

                    Customer customer = new Customer(
                            result.getInt("CustomerID"),
                            result.getString("FirstName"),
                            result.getString("Surname"),
                            result.getString("Address"),
                            result.getString("Email"),
                            result.getString("Phone"),
                            result.getString("Username"),
                            result.getString("Password"),
                            result.getString("PIN")
                    );

                    // Load the customer's accounts from SQL Server.
                    loadCustomerAccounts(connection, customer);

                    CustomerStore.currentCustomer = customer;

                    CustomerStore.customers.removeIf(
                            c -> c.getCustomerID()
                                    == customer.getCustomerID()
                    );

                    CustomerStore.addCustomer(customer);

                    try {
                        BankingApp.showDashboard();

                    } catch (Exception e) {
                        messageLabel.setText(
                                "Could not open dashboard."
                        );
                        e.printStackTrace();
                    }
                }
            }

        } catch (Exception e) {

            messageLabel.setText(
                    "Login failed. Please try again."
            );
            e.printStackTrace();
        }
    }

    private void loadCustomerAccounts(
            Connection connection, Customer customer)
            throws Exception {

        String accountSQL =
                "SELECT AccountNumber, AccountType, Balance, "
                + "Branch, CompanyName, CompanyAddress "
                + "FROM Accounts WHERE CustomerID = ? "
                + "ORDER BY AccountNumber";

        try (PreparedStatement statement =
                     connection.prepareStatement(accountSQL)) {

            statement.setInt(1, customer.getCustomerID());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    int accountNumber =
                            result.getInt("AccountNumber");

                    double balance =
                            result.getBigDecimal("Balance").doubleValue();

                    String accountType =
                            result.getString("AccountType");

                    String branch =
                            result.getString("Branch");

                    if (accountType.equalsIgnoreCase("Savings")) {

                        customer.addAccount(
                                new SavingsAccount(
                                        accountNumber,
                                        balance,
                                        branch
                                )
                        );

                    } else if (accountType.equalsIgnoreCase("Investment")) {

                        customer.addAccount(
                                new InvestmentAccount(
                                        accountNumber,
                                        balance,
                                        branch
                                )
                        );

                    } else if (accountType.equalsIgnoreCase("Cheque")) {

                        customer.addAccount(
                                new ChequeAccount(
                                        accountNumber,
                                        balance,
                                        branch,
                                        result.getString("CompanyName"),
                                        result.getString("CompanyAddress")
                                )
                        );
                    }
                }
            }
        }

        System.out.println(
                "Loaded " + customer.getAccounts().size()
                        + " customer accounts."
        );
    }

    @FXML
    private void handleRegister() {

        try {
            BankingApp.showRegister();

        } catch (Exception e) {
            messageLabel.setText(
                    "Could not open registration screen."
            );
            e.printStackTrace();
        }
    }
}