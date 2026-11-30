package org.example;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Fake : vraie implémentation simplifiée, stockage dans une Map. */
public class InMemoryContactRepository implements ContactRepository {

    private final Map<String, Contact> contactList = new ConcurrentHashMap<>();

    @Override
    public void save(Contact contact) {
        contactList.put(generateKey(contact.getFirstName(), contact.getLastName()), contact);
    }

    @Override
    public boolean existsByName(String firstName, String lastName) {
        return contactList.containsKey(generateKey(firstName, lastName));
    }

    @Override
    public Collection<Contact> findAll() {
        return contactList.values();
    }

    private String generateKey(String firstName, String lastName) {
        return String.format("%s-%s", firstName, lastName);
    }
}
