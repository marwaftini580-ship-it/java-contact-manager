package org.example;

public class Main {
    public static void main(String[] args) {
        ContactManager manager = new ContactManager();
        manager.addContact("marwa", "ftini", "0123456789");
        manager.getAllContacts().forEach(c ->
                System.out.println(c.getFirstName() + " " + c.getLastName() + " : " + c.getPhoneNumber()));
    }
}
