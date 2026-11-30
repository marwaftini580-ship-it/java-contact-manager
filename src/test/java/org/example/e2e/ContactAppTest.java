package org.example.e2e;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContactAppTest {

    private static final String APP_URL = resolveAppUrl();

    private WebDriver driver;

    private static String resolveAppUrl() {
        Path localPath = Paths.get("src/test/resources/app/index.html").toAbsolutePath();
        if (Files.exists(localPath)) {
            return localPath.toUri().toString();
        }
        URL resource = ContactAppTest.class.getResource("/app/index.html");
        if (resource != null) {
            try {
                return Paths.get(resource.toURI()).toUri().toString();
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }
        throw new IllegalStateException("index.html introuvable dans src/test/resources/app/index.html");
    }

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.get(APP_URL);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("La page s'ouvre avec le bon titre")
    void shouldOpenPageWithTitle() {
        assertEquals("Gestionnaire de contacts", driver.getTitle());
    }

    @Test
    @DisplayName("Trouver les éléments avec différents localisateurs")
    void shouldFindElementsWithDifferentLocators() {
        WebElement firstName = driver.findElement(By.id("firstName"));
        WebElement phone = driver.findElement(By.name("phoneNumber"));
        WebElement addButton = driver.findElement(By.cssSelector("[data-testid='add-btn']"));
        WebElement title = driver.findElement(By.tagName("h1"));
        WebElement helpLink = driver.findElement(By.linkText("Aide"));
        WebElement count = driver.findElement(By.xpath("//span[@id='contactCount']"));

        assertTrue(firstName.isDisplayed());
        assertEquals("phone", phone.getDomAttribute("id"));
        assertEquals("Ajouter", addButton.getText());
        assertEquals("Gestionnaire de contacts", title.getText());
        assertEquals("Aide", helpLink.getText());
        assertEquals("0", count.getText());
    }

    @Test
    @DisplayName("Mini-exercice : deux localisateurs par élément")
    void shouldFindElementsWithTwoLocatorsEach() {
        WebElement lastName1 = driver.findElement(By.id("lastName"));
        WebElement lastName2 = driver.findElement(By.cssSelector("[data-testid='last-name']"));
        assertEquals(lastName1, lastName2);

        WebElement empty1 = driver.findElement(By.id("emptyMsg"));
        WebElement empty2 = driver.findElement(By.xpath("//p[text()='Aucun contact pour le moment.']"));
        assertTrue(empty1.isDisplayed());
        assertEquals("Aucun contact pour le moment.", empty2.getText());

        WebElement search1 = driver.findElement(By.id("search"));
        WebElement search2 = driver.findElement(By.cssSelector("input[placeholder*='Rechercher']"));
        assertTrue(search1.isDisplayed());
        assertEquals(search1, search2);
    }

    @Test
    @DisplayName("Ajouter un contact valide")
    void shouldAddContact() {
        driver.findElement(By.id("firstName")).sendKeys("John");
        driver.findElement(By.id("lastName")).sendKeys("Doe");
        driver.findElement(By.id("phone")).sendKeys("0123456789");
        driver.findElement(By.id("addBtn")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement success = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("successMsg")));

        assertEquals("Contact ajouté avec succès", success.getText());
        assertEquals("1", driver.findElement(By.id("contactCount")).getText());

        List<WebElement> rows = driver.findElements(By.cssSelector("tr.contact-row"));
        assertEquals(1, rows.size());
        assertEquals("Doe", rows.get(0).findElement(By.className("last-name")).getText());
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" \"{1}\" \"{2}\" -> {3}")
    @DisplayName("Afficher le bon message d'erreur")
    @CsvSource({
            "'', Doe, 0123456789, Le prénom est obligatoire",
            "John, '', 0123456789, Le nom est obligatoire",
            "John, Doe, '', Le numéro de téléphone est obligatoire",
            "John, Doe, 123, Le numéro doit contenir 10 chiffres",
            "John, Doe, 01234abcde, Le numéro ne doit contenir que des chiffres",
            "John, Doe, 1234567890, Le numéro doit commencer par 0"
    })
    void shouldShowErrorMessage(String firstName, String lastName, String phone, String expected) {
        driver.findElement(By.id("firstName")).sendKeys(firstName);
        driver.findElement(By.id("lastName")).sendKeys(lastName);
        driver.findElement(By.id("phone")).sendKeys(phone);
        driver.findElement(By.id("addBtn")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("errorMsg")));

        assertEquals(expected, error.getText());
        assertEquals("0", driver.findElement(By.id("contactCount")).getText());
    }
}