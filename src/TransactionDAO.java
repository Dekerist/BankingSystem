import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TransactionDAO {

    // Represents one transaction in the history.
    public static class TransactionHistoryEntry {

        private int transactionID;
        private int accountNumber;
        private String transactionType;
        private BigDecimal amount;
        private LocalDateTime transactionDate;
        private String transactionStatus;

        public TransactionHistoryEntry(
                int transactionID,
                int accountNumber,
                String transactionType,
                BigDecimal amount,
                LocalDateTime transactionDate,
                String transactionStatus) {

            this.transactionID = transactionID;
            this.accountNumber = accountNumber;
            this.transactionType = transactionType;
            this.amount = amount;
            this.transactionDate = transactionDate;
            this.transactionStatus = transactionStatus;
        }

        public int getTransactionID() {
            return transactionID;
        }

        public int getAccountNumber() {
            return accountNumber;
        }

        public String getTransactionType() {
            return transactionType;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public LocalDateTime getTransactionDate() {
            return transactionDate;
        }

        public String getTransactionStatus() {
            return transactionStatus;
        }
    }

    // Deposit and withdrawal operations.
    public BigDecimal performTransaction(
            int customerID,
            int accountNumber,
            BigDecimal amount,
            String transactionType) throws SQLException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Invalid transaction amount.");
        }

        if (!transactionType.equals("Deposit")
                && !transactionType.equals("Withdrawal")) {
            throw new SQLException("Invalid transaction type.");
        }

        String updateSQL;

        if (transactionType.equals("Deposit")) {

            updateSQL =
                    "UPDATE Accounts "
                    + "SET Balance = Balance + ? "
                    + "WHERE AccountNumber = ? AND CustomerID = ?";

        } else {

            updateSQL =
                    "UPDATE Accounts "
                    + "SET Balance = Balance - ? "
                    + "WHERE AccountNumber = ? "
                    + "AND CustomerID = ? "
                    + "AND AccountType <> 'Savings' "
                    + "AND Balance >= ?";
        }

        String transactionSQL =
                "INSERT INTO Transactions "
                + "(AccountID, TransactionType, Amount, "
                + "TransactionDate, TransactionStatus) "
                + "SELECT AccountID, ?, ?, SYSDATETIME(), 'Successful' "
                + "FROM Accounts "
                + "WHERE AccountNumber = ? AND CustomerID = ?";

        String balanceSQL =
                "SELECT Balance FROM Accounts "
                + "WHERE AccountNumber = ? AND CustomerID = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            connection.setAutoCommit(false);

            try {

                int updatedRows;

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSQL)) {

                    statement.setBigDecimal(1, amount);
                    statement.setInt(2, accountNumber);
                    statement.setInt(3, customerID);

                    if (transactionType.equals("Withdrawal")) {
                        statement.setBigDecimal(4, amount);
                    }

                    updatedRows = statement.executeUpdate();
                }

                if (updatedRows != 1) {

                    if (transactionType.equals("Withdrawal")) {

                        String checkSQL =
                                "SELECT AccountType, Balance "
                                + "FROM Accounts "
                                + "WHERE AccountNumber = ? "
                                + "AND CustomerID = ?";

                        try (PreparedStatement checkStatement =
                                     connection.prepareStatement(checkSQL)) {

                            checkStatement.setInt(1, accountNumber);
                            checkStatement.setInt(2, customerID);

                            try (ResultSet result =
                                         checkStatement.executeQuery()) {

                                if (!result.next()) {
                                    throw new SQLException("Account not found.");
                                }

                                if ("Savings".equalsIgnoreCase(
                                        result.getString("AccountType"))) {
                                    throw new SQLException(
                                            "Savings accounts do not allow withdrawals."
                                    );
                                }

                                throw new SQLException("Insufficient funds.");
                            }
                        }
                    }

                    throw new SQLException("Account not found.");
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(transactionSQL)) {

                    statement.setString(1, transactionType);
                    statement.setBigDecimal(2, amount);
                    statement.setInt(3, accountNumber);
                    statement.setInt(4, customerID);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Transaction could not be recorded."
                        );
                    }
                }

                BigDecimal newBalance;

                try (PreparedStatement statement =
                             connection.prepareStatement(balanceSQL)) {

                    statement.setInt(1, accountNumber);
                    statement.setInt(2, customerID);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Could not retrieve updated balance."
                            );
                        }

                        newBalance = result.getBigDecimal("Balance");
                    }
                }

                connection.commit();

                return newBalance;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // Retrieve transaction history for a customer.
    public ArrayList<TransactionHistoryEntry> getCustomerTransactionHistory(
            int customerID) throws SQLException {

        ArrayList<TransactionHistoryEntry> transactions =
                new ArrayList<>();

        String sql =
                "SELECT t.TransactionID, a.AccountNumber, "
                + "t.TransactionType, t.Amount, t.TransactionDate, "
                + "t.TransactionStatus "
                + "FROM Transactions t "
                + "INNER JOIN Accounts a ON t.AccountID = a.AccountID "
                + "WHERE a.CustomerID = ? "
                + "ORDER BY t.TransactionDate DESC, t.TransactionID DESC";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerID);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        TransactionHistoryEntry entry =
                                new TransactionHistoryEntry(
                                        result.getInt("TransactionID"),
                                        result.getInt("AccountNumber"),
                                        result.getString("TransactionType"),
                                        result.getBigDecimal("Amount"),
                                        result.getTimestamp("TransactionDate")
                                                .toLocalDateTime(),
                                        result.getString("TransactionStatus")
                                );

                        transactions.add(entry);
                    }
                }
            }
        }

        return transactions;
    }
}