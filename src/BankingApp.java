import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class BankingApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {

        primaryStage = stage;

        showLogin();

        primaryStage.setTitle("Banking System");
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void showLogin() throws Exception {
        Parent root = loadScreen("/login.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showRegister() throws Exception {
        Parent root = loadScreen("/register.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showDashboard() throws Exception {
        Parent root = loadScreen("/dashboard.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showProfile() throws Exception {
        Parent root = loadScreen("/profile.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showOpenAccount() throws Exception {
        Parent root = loadScreen("/openaccount.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showMyAccounts() throws Exception {
        Parent root = loadScreen("/myaccounts.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showDeposit() throws Exception {
        Parent root = loadScreen("/deposit.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showWithdraw() throws Exception {
        Parent root = loadScreen("/withdraw.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showTransactionHistory() throws Exception {
        Parent root = loadScreen("/transactionhistory.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showChangePin() throws Exception {
        Parent root = loadScreen("/changePin.fxml");
        primaryStage.setScene(new Scene(root));
    }

    public static void showChangePassword() throws Exception {
        Parent root = loadScreen("/changePassword.fxml");
        primaryStage.setScene(new Scene(root));
    }

    private static Parent loadScreen(String fileName) throws Exception {

        URL location = BankingApp.class.getResource(fileName);

        if (location == null) {
            throw new Exception("Screen not found: " + fileName);
        }

        FXMLLoader loader = new FXMLLoader(location);

        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}