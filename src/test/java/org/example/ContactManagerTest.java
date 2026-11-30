package org.example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContactManagerTest {

    private ContactManager contactManager;

    // ---------- Cycle de vie ----------

    @BeforeAll
    public static void setupAll() {
        System.out.println("Début des tests : @BeforeAll (1 seule fois)");
    }

    @BeforeEach
    public void setup() {
        // Nouveau gestionnaire vide avant CHAQUE test => tests indépendants
        contactManager = new ContactManager();
    }

    @AfterEach
    public void tearDown() {
        System.out.println("Fin d'un test : @AfterEach");
    }

    @AfterAll
    public static void tearDownAll() {
        System.out.println("Fin de tous les tests : @AfterAll (1 seule fois)");
    }

    // ---------- Cas normal ----------

    @Test
    @DisplayName("Should Create Contact When Data Is Valid")
    public void shouldCreateContact() {
        // 1. Arrange : fait dans setup()
        // 2. Act
        // CORRECTION : le numéro doit avoir 10 chiffres et commencer par 0
        contactManager.addContact("marwa", "ftini", "0123456789");

        // 3. Assert
        assertFalse(contactManager.getAllContacts().isEmpty());
        assertEquals(1, contactManager.getAllContacts().size());
        assertTrue(contactManager.getAllContacts().stream()
                .filter(contact -> contact.getFirstName().equals("marwa") &&
                        contact.getLastName().equals("ftini"))
                .findAny()
                .isPresent());
    }

    // ---------- Étape 17 : valeurs null ----------

    @Test
    @DisplayName("Should Not Create Contact When First Name is Null")
    public void shouldThrowRuntimeExceptionWhenFirstNameIsNull() {
        assertThrows(RuntimeException.class, () -> {
            contactManager.addContact(null, "Doe", "0123456789");
        });
    }

    @Test
    @DisplayName("Should Not Create Contact When Last Name is Null")
    public void shouldThrowRuntimeExceptionWhenLastNameIsNull() {
        assertThrows(RuntimeException.class, () -> {
            contactManager.addContact("John", null, "0123456789");
        });
    }

    @Test
    @DisplayName("Should Not Create Contact When Phone Number is Null")
    public void shouldThrowRuntimeExceptionWhenPhoneNumberIsNull() {
        assertThrows(RuntimeException.class, () -> {
            contactManager.addContact("John", "Doe", null);
        });
    }

    // ---------- Exercice 1 : null géré avec un message clair ----------

    @Test
    @DisplayName("Should Give A Clear Message When First Name is Null")
    public void shouldGiveClearMessageWhenFirstNameIsNull() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact(null, "Doe", "0123456789"));
        assertEquals("First Name Cannot be null or empty", e.getMessage());
    }

    @Test
    @DisplayName("Should Give A Clear Message When Last Name is Null")
    public void shouldGiveClearMessageWhenLastNameIsNull() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", null, "0123456789"));
        assertEquals("Last Name Cannot be null or empty", e.getMessage());
    }

    @Test
    @DisplayName("Should Give A Clear Message When Phone Number is Null")
    public void shouldGiveClearMessageWhenPhoneNumberIsNull() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", null));
        assertEquals("Phone Number Cannot be null or empty", e.getMessage());
    }

    // ---------- Exercices 2, 3, 4 : règles du téléphone ----------

    @Test
    @DisplayName("Should Not Create Contact When Phone Number Has 9 Digits")
    public void shouldNotCreateContactWhenPhoneHas9Digits() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "012345678"));
        assertEquals("Phone Number Should be 10 Digits Long", e.getMessage());
    }

    @Test
    @DisplayName("Should Not Create Contact When Phone Number Contains Letters")
    public void shouldNotCreateContactWhenPhoneContainsLetters() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "01234abcde"));
        assertEquals("Phone Number Contain only digits", e.getMessage());
    }

    @Test
    @DisplayName("Should Not Create Contact When Phone Number Does Not Start With 0")
    public void shouldNotCreateContactWhenPhoneDoesNotStartWith0() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "1234567890"));
        assertEquals("Phone Number Should Start with 0", e.getMessage());
    }

    // ---------- Exercice 5 : doublon ----------

    @Test
    @DisplayName("Should Not Create Duplicate Contact")
    public void shouldNotCreateDuplicateContact() {
        contactManager.addContact("John", "Doe", "0123456789");

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", "0123456789"));
        assertEquals("Contact Already Exists", e.getMessage());
        assertEquals(1, contactManager.getAllContacts().size());
    }

    // =====================================================================
    //                     TESTS PARAMÉTRÉS (@ParameterizedTest)
    // =====================================================================

    // ---------- Source n°1 : @MethodSource ----------

    @DisplayName("Method Source Case - Phone Number should match the required Format")
    @ParameterizedTest
    @MethodSource("phoneNumberList")
    public void shouldTestPhoneNumberFormatUsingMethodSource(String phoneNumber) {
        contactManager.addContact("John", "Doe", phoneNumber);
        assertFalse(contactManager.getAllContacts().isEmpty());
        assertEquals(1, contactManager.getAllContacts().size());
    }

    // static obligatoire (JUnit l'appelle avant de créer l'objet de test)
    static List<String> phoneNumberList() {
        return Arrays.asList("0123456789", "0123456798", "0123456897");
    }

    // ---------- Source n°2 : @CsvFileSource (src/test/resources/data.csv) ----------

    @DisplayName("CSV File Source Case - Phone Number should match the required Format")
    @ParameterizedTest
    @CsvFileSource(resources = "/data.csv")
    public void shouldTestPhoneNumberFormatUsingCSVFileSource(String phoneNumber) {
        contactManager.addContact("John", "Doe", phoneNumber);
        assertFalse(contactManager.getAllContacts().isEmpty());
        assertEquals(1, contactManager.getAllContacts().size());
    }

    // ---------- Source n°3 : @ValueSource ----------

    @DisplayName("Value Source Case - Phone Number should match the required Format")
    @ParameterizedTest
    @ValueSource(strings = {"0123456789", "0123456798", "0123456897"})
    public void shouldTestContactCreationUsingValueSource(String phoneNumber) {
        contactManager.addContact("John", "Doe", phoneNumber);
        assertFalse(contactManager.getAllContacts().isEmpty());
        assertEquals(1, contactManager.getAllContacts().size());
    }

    // =====================================================================
    //                     EXERCICES DES TESTS PARAMÉTRÉS
    // =====================================================================

    // Exercice 1 : numéros invalides avec @ValueSource
    @DisplayName("Exercise 1 - Invalid Phone Number should throw (ValueSource)")
    @ParameterizedTest
    @ValueSource(strings = {"123", "01234abcde", "1234567890","012345678","01234567890"})
    public void shouldThrowExceptionForInvalidPhoneUsingValueSource(String phoneNumber) {
        assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", phoneNumber));
        assertTrue(contactManager.getAllContacts().isEmpty());
    }

    // Exercice 2 : la même liste, mais avec @MethodSource
    @DisplayName("Exercise 2 - Invalid Phone Number should throw (MethodSource)")
    @ParameterizedTest
    @MethodSource("invalidPhoneNumberList")
    public void shouldThrowExceptionForInvalidPhoneUsingMethodSource(String phoneNumber) {
        assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", phoneNumber));
        assertTrue(contactManager.getAllContacts().isEmpty());
    }

    static List<String> invalidPhoneNumberList() {
        return Arrays.asList("123", "01234abcde", "1234567890");
    }

    // Exercice 3 : 5 numéros invalides lus dans src/test/resources/invalid.csv
    @DisplayName("Exercise 3 - Invalid Phone Number should throw (CsvFileSource)")
    @ParameterizedTest
    @CsvFileSource(resources = "/invalid.csv")
    public void shouldThrowExceptionForInvalidPhoneUsingCsvFileSource(String phoneNumber) {
        assertThrows(RuntimeException.class,
                () -> contactManager.addContact("John", "Doe", phoneNumber));
        assertTrue(contactManager.getAllContacts().isEmpty());
    }

    // Exercice 4 (réponse) : assertEquals(1, size()) réussit à chaque exécution,
    // même avec plusieurs valeurs, grâce à @BeforeEach : un ContactManager
    // neuf et VIDE est recréé avant CHAQUE exécution (donc avant chaque valeur).
}
