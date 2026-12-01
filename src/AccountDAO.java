import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class AccountDAO {

    // ACCOUNT DETAILS CLASS
    public static class AccountDetails {

        private final int accountNumber;
        private final String accountType;
        private final BigDecimal balance;
        private final String branch;
        private final String companyName;
        private final String companyAddress;

        public AccountDetails(
                int accountNumber,
                String accountType,
                BigDecimal balance,
                String branch,
                String companyName,
                String companyAddress) {

            this.accountNumber = accountNumber;
            this.accountType = accountType;
            this.balance = balance;
            this.branch = branch;
            this.companyName = companyName;
            this.companyAddress = companyAddress;
        }

        public int getAccountNumber() {
            return accountNumber;
        }

        public String getAccountType() {
            return accountType;
        }

        public BigDecimal getBalance() {
            return balance;
        }

        public String getBranch() {
            return branch;
        }

        public String getCompanyName() {
            return companyName;
        }

        public String getCompanyAddress() {
            return companyAddress;
        }
    }

    // OPEN ACCOUNT
    public int openAccount(
            int customerID,
            String accountType,
            double deposit,
            String branch,
            String companyName,
            String companyAddress) throws SQLException {

        String numberSQL =
                "SELECT ISNULL(MAX(AccountNumber), 1000) + 1 AS NextNumber "
                + "FROM Accounts WITH (UPDLOCK, HOLDLOCK)";

        String insertSQL =
                "INSERT INTO Accounts "
                + "(AccountNumber, CustomerID, AccountType, "
                + "Balance, Branch, CompanyName, CompanyAddress) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            connection.setAutoCommit(false);

            connection.setTransactionIsolation(
                    Connection.TRANSACTION_SERIALIZABLE
            );

            try {

                int accountNumber;

                try (
                    PreparedStatement numberStatement =
                            connection.prepareStatement(numberSQL);
                    ResultSet result = numberStatement.executeQuery()
                ) {

                    result.next();
                    accountNumber = result.getInt("NextNumber");
                }

                try (PreparedStatement insertStatement =
                             connection.prepareStatement(insertSQL)) {

                    insertStatement.setInt(1, accountNumber);
                    insertStatement.setInt(2, customerID);
                    insertStatement.setString(3, accountType);
                    insertStatement.setBigDecimal(
                            4, BigDecimal.valueOf(deposit)
                    );
                    insertStatement.setString(5, branch);
                    insertStatement.setString(6, companyName);
                    insertStatement.setString(7, companyAddress);

                    insertStatement.executeUpdate();
                }

                connection.commit();

                return accountNumber;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }
        }
    }

    // GET CUSTOMER ACCOUNTS
    public ArrayList<AccountDetails> getCustomerAccounts(int customerID)
            throws SQLException {

        ArrayList<AccountDetails> accounts = new ArrayList<>();

        String sql =
                "SELECT AccountNumber, AccountType, Balance, Branch, "
                + "CompanyName, CompanyAddress "
                + "FROM Accounts WHERE CustomerID = ? "
                + "ORDER BY AccountNumber";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerID);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        AccountDetails account = new AccountDetails(
                                result.getInt("AccountNumber"),
                                result.getString("AccountType"),
                                result.getBigDecimal("Balance"),
                                result.getString("Branch"),
                                result.getString("CompanyName"),
                                result.getString("CompanyAddress")
                        );

                        accounts.add(account);
                    }
                }
            }
        }

        return accounts;
    }
}