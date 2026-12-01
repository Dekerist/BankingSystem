import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileController {

    @FXML private Label customerIDLabel;
    @FXML private Label firstNameLabel;
    @FXML private Label surnameLabel;
    @FXML private Label addressLabel;
    @FXML private Label emailLabel;
    @FXML private Label phoneLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    public void initialize() {

        Customer customer = CustomerStore.currentCustomer;

        if (customer == null) {
            showMessage("Please log in first.");
            return;
        }

        try {

            CustomerDAO.CustomerProfile profile =
                    customerDAO.getCustomerProfile(
                            customer.getCustomerID()
                    );

            if (profile == null) {
                showMessage("Customer profile not found.");
                return;
            }

            customerIDLabel.setText(
                    "Customer ID: " + profile.getCustomerID()
            );

            firstNameLabel.setText(
                    "First Name: " + profile.getFirstName()
            );

            surnameLabel.setText(
                    "Surname: " + profile.getSurname()
            );

            addressLabel.setText(
                    "Address: " + profile.getAddress()
            );

            emailLabel.setText(
                    "Email: " + profile.getEmail()
            );

            phoneLabel.setText(
                    "Phone: " + profile.getPhone()
            );

        } catch (Exception e) {

            showMessage("Could not load customer profile.");
            e.printStackTrace();
        }
    }

    private void showMessage(String message) {

        customerIDLabel.setText(message);
        firstNameLabel.setText("");
        surnameLabel.setText("");
        addressLabel.setText("");
        emailLabel.setText("");
        phoneLabel.setText("");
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