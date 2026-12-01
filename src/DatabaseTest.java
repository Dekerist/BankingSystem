import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        System.out.println("Testing SQL Server connection...");

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection != null) {
                System.out.println("SUCCESS: Connected to BankingSystem database!");
            } else {
                System.out.println("FAILED: Could not connect to database.");
            }

        } catch (Exception e) {
            System.out.println("Database test failed!");
            e.printStackTrace();
        }
    }
}