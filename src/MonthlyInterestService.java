import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MonthlyInterestService {

    public static String applyMonthlyInterest(int customerID) {

        StringBuilder report = new StringBuilder();

        String selectSQL =
                "SELECT AccountID, AccountNumber, AccountType, Balance " +
                "FROM Accounts " +
                "WHERE CustomerID = ? " +
                "AND AccountType IN ('Savings', 'Investment')";

        String checkSQL =
                "SELECT COUNT(*) FROM Transactions " +
                "WHERE AccountID = ? " +
                "AND TransactionType = 'Interest Payment' " +
                "AND TransactionStatus = 'Successful' " +
                "AND YEAR(TransactionDate) = YEAR(GETDATE()) " +
                "AND MONTH(TransactionDate) = MONTH(GETDATE())";

        String updateSQL =
                "UPDATE Accounts SET Balance = ? WHERE AccountID = ?";

        String insertSQL =
                "INSERT INTO Transactions " +
                "(AccountID, TransactionType, Amount, TransactionDate, TransactionStatus) " +
                "VALUES (?, 'Interest Payment', ?, SYSDATETIME(), 'Successful')";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return "Database connection failed.";
            }

            connection.setAutoCommit(false);

            try (
                PreparedStatement selectStatement =
                        connection.prepareStatement(selectSQL);

                PreparedStatement checkStatement =
                        connection.prepareStatement(checkSQL);

                PreparedStatement updateStatement =
                        connection.prepareStatement(updateSQL);

                PreparedStatement insertStatement =
                        connection.prepareStatement(insertSQL)
            ) {

                selectStatement.setInt(1, customerID);

                try (ResultSet accounts =
                        selectStatement.executeQuery()) {

                    while (accounts.next()) {

                        int accountID = accounts.getInt("AccountID");
                        int accountNumber = accounts.getInt("AccountNumber");

                        String accountType =
                                accounts.getString("AccountType");

                        BigDecimal balance =
                                accounts.getBigDecimal("Balance");

                        checkStatement.setInt(1, accountID);

                        try (ResultSet checkResult =
                                checkStatement.executeQuery()) {

                            checkResult.next();

                            if (checkResult.getInt(1) > 0) {

                                report.append("Account ")
                                        .append(accountNumber)
                                        .append(": Interest already paid this month.\n");

                                continue;
                            }
                        }

                        BigDecimal rate;

                        if ("Savings".equalsIgnoreCase(accountType)) {
                            rate = new BigDecimal("0.0005");
                        } else {
                            rate = new BigDecimal("0.05");
                        }

                        BigDecimal interest = balance
                                .multiply(rate)
                                .setScale(2, RoundingMode.HALF_UP);

                        if (interest.compareTo(BigDecimal.ZERO) <= 0) {
                            continue;
                        }

                        BigDecimal newBalance = balance.add(interest);

                        updateStatement.setBigDecimal(1, newBalance);
                        updateStatement.setInt(2, accountID);
                        updateStatement.executeUpdate();

                        insertStatement.setInt(1, accountID);
                        insertStatement.setBigDecimal(2, interest);
                        insertStatement.executeUpdate();

                        report.append("Account ")
                                .append(accountNumber)
                                .append(" (")
                                .append(accountType)
                                .append("): BWP ")
                                .append(interest)
                                .append(" interest paid.\n");
                    }
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }

            return report.length() == 0
                    ? "No eligible accounts were found."
                    : report.toString();

        } catch (SQLException e) {

            e.printStackTrace();

            return "Monthly interest payment failed: " + e.getMessage();
        }
    }
}