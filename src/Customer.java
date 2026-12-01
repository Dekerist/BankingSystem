import java.util.ArrayList;

public class Customer {

    private int customerID;
    private String firstName;
    private String surname;
    private String address;
    private String email;
    private String phone;

    private String username;
    private String password;
    private String pin;

    private ArrayList<Account> accounts;

    public Customer(int customerID, String firstName,
                    String surname, String address) {

        this(customerID, firstName, surname, address,
             "", "", "kgosi", "12345", "1234");
    }

    public Customer(int customerID, String firstName,
                    String surname, String address,
                    String username, String password, String pin) {

        this(customerID, firstName, surname, address,
             "", "", username, password, pin);
    }

    public Customer(int customerID, String firstName,
                    String surname, String address,
                    String email, String phone,
                    String username, String password, String pin) {

        this.customerID = customerID;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.pin = pin;

        accounts = new ArrayList<>();
    }

    public boolean login(String username, String password) {
        return this.username.equals(username)
                && this.password.equals(password);
    }

    public boolean changePin(String currentPin, String newPin) {

        if (!this.pin.equals(currentPin)) {
            return false;
        }

        if (newPin == null || !newPin.matches("[0-9]{4}")) {
            return false;
        }

        this.pin = newPin;
        return true;
    }

    public void openSavingsAccount(int accountNumber,
                                   double initialBalance,
                                   String branch) {

        SavingsAccount savings = new SavingsAccount(
                accountNumber, initialBalance, branch);

        accounts.add(savings);
    }

    public void openInvestmentAccount(int accountNumber,
                                      double initialBalance,
                                      String branch) {

        InvestmentAccount investment = new InvestmentAccount(
                accountNumber, initialBalance, branch);

        accounts.add(investment);
    }

    public void openChequeAccount(int accountNumber,
                                  double initialBalance,
                                  String branch,
                                  String companyName,
                                  String companyAddress) {

        ChequeAccount cheque = new ChequeAccount(
                accountNumber, initialBalance, branch,
                companyName, companyAddress);

        accounts.add(cheque);
    }

    public void addAccount(Account account) {
        accounts.add(account);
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

    public String getUsername() {
        return username;
    }

    public ArrayList<Account> getAccounts() {
        return accounts;
    }

    public void displayCustomer() {

        System.out.println("Customer ID: " + customerID);
        System.out.println("First Name: " + firstName);
        System.out.println("Surname: " + surname);
        System.out.println("Address: " + address);
        System.out.println("Email: " + email);
        System.out.println("Phone: " + phone);
        System.out.println("Number of Accounts: " + accounts.size());
    }
}