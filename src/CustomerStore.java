import java.util.ArrayList;

public class CustomerStore {

    public static ArrayList<Customer> customers = new ArrayList<>();

    // Stores the customer who is currently logged in
    public static Customer currentCustomer = null;

    static {
        customers.add(new Customer(
            1,
            "Kgosi",
            "Motlogelwa",
            "Gaborone",
            "kgosi@example.com",
            "71234567",
            "kgosi",
            "12345",
            "1234"
        ));
    }

    public static void addCustomer(Customer customer) {
        customers.add(customer);
    }
}