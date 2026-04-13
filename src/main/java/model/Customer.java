package model;

import java.io.Serializable;

/**
 * Serializable POJO representing a hotel customer.
 */
public class Customer implements Serializable {
    private static final long serialVersionUID = 3L;

    private String customerId;
    private String name;
    private String phone;
    private String email;

    /**
     * Constructs a new Customer.
     * @param customerId The customer's ID
     * @param name The customer's full name
     * @param phone The customer's phone number
     * @param email The customer's email address
     */
    public Customer(String customerId, String name, String phone, String email) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    /** @return The customer ID */
    public String getCustomerId() { return customerId; }

    /** @return The customer's name */
    public String getName() { return name; }

    /** @return The customer's phone number */
    public String getPhone() { return phone; }

    /** @return The customer's email address */
    public String getEmail() { return email; }
}
