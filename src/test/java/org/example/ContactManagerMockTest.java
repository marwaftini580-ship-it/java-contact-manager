package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ContactManagerMockTest {

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ContactManager contactManager;

    // ===== Cas 1 : contact valide et nouveau → save appelée =====
    @Test
    void shouldSaveContactWhenValidAndNew() {
        contactManager.addContact("John", "Doe", "0123456789");

        verify(contactRepository).save(any(Contact.class));
    }

    // ===== Cas 2 : contact déjà existant → save NON appelée =====
    @Test
    void shouldThrowWhenContactAlreadyExists() {
        when(contactRepository.existsByName("John", "Doe")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "0123456789"));

        assertEquals("Contact Already Exists", exception.getMessage());
        verify(contactRepository, never()).save(any(Contact.class));
    }

    // ===== Cas 3 : numéro invalide → aucune interaction =====
    @Test
    void shouldNotCallRepositoryWhenPhoneNumberIsInvalid() {
        assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "123"));

        verifyNoInteractions(contactRepository);
    }

    // ===== Contenu de la base simulé (étape 6b) =====
    @Test
    void shouldReturnAllContactsFromRepository() {
        Contact john = new Contact("John", "Doe", "0123456789");
        when(contactRepository.findAll()).thenReturn(List.of(john));

        Collection<Contact> result = contactManager.getAllContacts();

        assertEquals(1, result.size());
        assertTrue(result.contains(john));
    }

    // ===== Cas 5 : panne de base au moment de save =====
    @Test
    void shouldPropagateErrorWhenDatabaseIsDown() {
        doThrow(new RuntimeException("Database unavailable"))
                .when(contactRepository).save(any(Contact.class));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "0123456789"));

        assertEquals("Database unavailable", exception.getMessage());
    }
}




