package org.example;

import java.util.Collection;

public interface ContactRepository {

    void save(Contact contact);

    boolean existsByName(String firstName, String lastName);

    Collection<Contact> findAll();
}
