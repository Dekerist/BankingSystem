import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class CustomerDAO {

    // CHECK IF USERNAME EXISTS
    public boolean usernameExists(String username) throws SQLException {

        String sql =
                "SELECT CustomerID FROM Customers WHERE Username = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {
                    return result.next();
                }
            }
        }
    }

    // REGISTER CUSTOMER
    public Customer registerCustomer(
            String firstName,
            String surname,
            String address,
            String email,
            String phone,
            String username,
            String password,
            String pin) throws SQLException {

        String sql =
                "INSERT INTO Customers "
                + "(FirstName, Surname, Address, Email, Phone, "
                + "Username, Password, PIN) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, firstName);
                statement.setString(2, surname);
                statement.setString(3, address);
                statement.setString(4, email);
                statement.setString(5, phone);
                statement.setString(6, username);
                statement.setString(7, password);
                statement.setString(8, pin);

                int rowsInserted = statement.executeUpdate();

                if (rowsInserted > 0) {

                    try (ResultSet generatedKeys =
                                 statement.getGeneratedKeys()) {

                        if (generatedKeys.next()) {

                            int customerID = generatedKeys.getInt(1);

                            return new Customer(
                                    customerID,
                                    firstName,
                                    surname,
                                    address,
                                    email,
                                    phone,
                                    username,
                                    password,
                                    pin
                            );
                        }
                    }
                }
            }
        }

        return null;
    }

    // CUSTOMER LOGIN
    public Customer loginCustomer(String username, String password)
            throws SQLException {

        String sql =
                "SELECT CustomerID, FirstName, Surname, Address, "
                + "Email, Phone, Username, Password, PIN "
                + "FROM Customers "
                + "WHERE Username = ? AND Password = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, username);
                statement.setString(2, password);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        return null;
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

                    loadCustomerAccounts(connection, customer);

                    return customer;
                }
            }
        }
    }

    // LOAD CUSTOMER ACCOUNTS
    private void loadCustomerAccounts(
            Connection connection,
            Customer customer) throws SQLException {

        String sql =
                "SELECT AccountNumber, AccountType, Balance, "
                + "Branch, CompanyName, CompanyAddress "
                + "FROM Accounts WHERE CustomerID = ? "
                + "ORDER BY AccountNumber";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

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

    // CUSTOMER PROFILE
    public static class CustomerProfile {

        private final int customerID;
        private final String firstName;
        private final String surname;
        private final String address;
        private final String email;
        private final String phone;

        public CustomerProfile(
                int customerID,
                String firstName,
                String surname,
                String address,
                String email,
                String phone) {

            this.customerID = customerID;
            this.firstName = firstName;
            this.surname = surname;
            this.address = address;
            this.email = email;
            this.phone = phone;
        }

        public int getCustomerID() {
            return customerID;
        }

        public String getFirstName() {
            return firstName;
        }

        public String getSurname() {
            return surname;
        }

        public String getAddress() {
            return address;
        }

        public String getEmail() {
            return email;
        }

        public String getPhone() {
            return phone;
        }
    }

    // GET CUSTOMER PROFILE
    public CustomerProfile getCustomerProfile(int customerID)
            throws SQLException {

        String sql =
                "SELECT CustomerID, FirstName, Surname, "
                + "Address, Email, Phone "
                + "FROM Customers WHERE CustomerID = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerID);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        return new CustomerProfile(
                                result.getInt("CustomerID"),
                                result.getString("FirstName"),
                                result.getString("Surname"),
                                result.getString("Address"),
                                result.getString("Email"),
                                result.getString("Phone")
                        );
                    }
                }
            }
        }

        return null;
    }

    // CHANGE CUSTOMER PIN
    public boolean changeCustomerPin(
            int customerID,
            String currentPin,
            String newPin) throws SQLException {

        String sql =
                "UPDATE Customers SET PIN = ? "
                + "WHERE CustomerID = ? AND PIN = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, newPin);
                statement.setInt(2, customerID);
                statement.setString(3, currentPin);

                return statement.executeUpdate() == 1;
            }
        }
    }

    // CHANGE CUSTOMER PASSWORD
    public boolean changeCustomerPassword(
            int customerID,
            String currentPassword,
            String newPassword) throws SQLException {

        String sql =
                "UPDATE Customers SET Password = ? "
                + "WHERE CustomerID = ? AND Password = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, newPassword);
                statement.setInt(2, customerID);
                statement.setString(3, currentPassword);

                return statement.executeUpdate() == 1;
            }
        }
    }
}