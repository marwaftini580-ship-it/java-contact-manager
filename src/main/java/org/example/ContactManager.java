package org.example;

import java.util.Collection;

public class ContactManager {

    private final ContactRepository contactRepository;

    // Constructeur par défaut : utilisé par Main et par les anciens tests
    public ContactManager() {
        this(new InMemoryContactRepository());
    }

    // Constructeur d'injection : le test y passera un mock
    public ContactManager(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public void addContact(String firstName, String lastName, String phoneNumber) {
        Contact contact = new Contact(firstName, lastName, phoneNumber);
        validateContact(contact);
        checkIfContactAlreadyExist(contact);
        contactRepository.save(contact);
    }

    public Collection<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    void checkIfContactAlreadyExist(Contact contact) {
        if (contactRepository.existsByName(contact.getFirstName(), contact.getLastName())) {
            throw new RuntimeException("Contact Already Exists");
        }
    }

    private void validateContact(Contact contact) {
        contact.validateFirstName();
        contact.validateLastName();
        contact.validatePhoneNumber();
    }
}
