package org.example;

public class Contact {
    private String firstName;
    private String lastName;
    private String phoneNumber;

    public Contact(String firstName, String lastName, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // CORRECTION : on teste d'abord null, sinon isBlank() provoque une NullPointerException
    public void validateFirstName() {
        if (this.firstName == null || this.firstName.isBlank()) {
            throw new RuntimeException("First Name Cannot be null or empty");
        }
    }

    public void validateLastName() {
        if (this.lastName == null || this.lastName.isBlank()) {
            throw new RuntimeException("Last Name Cannot be null or empty");
        }
    }

    public void validatePhoneNumber() {
        if (this.phoneNumber == null || this.phoneNumber.isBlank()) {
            throw new RuntimeException("Phone Number Cannot be null or empty");
        }
        if (this.phoneNumber.length() != 10) {
            throw new RuntimeException("Phone Number Should be 10 Digits Long");
        }
        if (!this.phoneNumber.matches("\\d+")) {
            throw new RuntimeException("Phone Number Contain only digits");
        }
        if (!this.phoneNumber.startsWith("0")) {
            throw new RuntimeException("Phone Number Should Start with 0");
        }
    }
}
