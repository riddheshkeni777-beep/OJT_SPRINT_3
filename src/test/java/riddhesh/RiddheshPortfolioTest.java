package riddhesh;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.nio.file.Paths;
import java.time.Duration;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RiddheshPortfolioTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private String loginUrl;
    private long slowMs;

    @BeforeClass
    public void setUp() {
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);

        // manage(): window maximize, timeouts, cookies
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().deleteAllCookies();

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        loginUrl = Paths.get("src/main/resources/custom-login.html").toAbsolutePath().toUri().toString();
        slowMs = Long.parseLong(System.getProperty("slowMs", "2000"));
    }

    private void pause() {
        if (slowMs <= 0) {
            return;
        }
        try {
            Thread.sleep(slowMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test(priority = 1)
    public void testCustomLoginTextCheckboxKeysAndButton() {
        driver.get(loginUrl);
        Assert.assertEquals(driver.getTitle(), "Riddhesh Portfolio — Custom Login");
        pause();

        // text + keys (type wrong text, select all with COMMAND/CTRL, overwrite, TAB to password)
        WebElement userInput = driver.findElement(By.id("username"));
        userInput.sendKeys("wrong");
        pause();
        Keys modKey = System.getProperty("os.name").toLowerCase().contains("mac") ? Keys.COMMAND : Keys.CONTROL;
        userInput.sendKeys(modKey, "a");
        userInput.sendKeys("riddhesh@riddheshkeni.in");
        userInput.sendKeys(Keys.TAB);
        pause();

        WebElement passInput = driver.findElement(By.id("password"));
        passInput.sendKeys("Riddhesh@123");
        pause();

        // checkbox + click
        WebElement rememberCheckbox = driver.findElement(By.id("rememberMe"));
        if (!rememberCheckbox.isSelected()) {
            rememberCheckbox.click();
        }
        Assert.assertTrue(rememberCheckbox.isSelected(), "Checkbox should be selected");
        pause();

        // button + click
        WebElement loginButton = driver.findElement(By.id("loginBtn"));
        loginButton.click();

        // verify text
        WebElement status = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("status")));
        Assert.assertTrue(status.getText().contains("Login successful"), "Unexpected status: " + status.getText());
        pause();
    }

    @Test(priority = 2)
    public void testWindowsSwitchToRiddheshPortfolio() {
        String loginWindow = driver.getWindowHandle();

        // click link that opens https://riddheshkeniportfolio.netlify.app/ in a new window/tab
        WebElement portalLink = wait.until(ExpectedConditions.elementToBeClickable(By.id("portalLink")));
        portalLink.click();

        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        Set<String> allWindows = driver.getWindowHandles();
        String portfolioWindow = null;

        for (String handle : allWindows) {
            if (!handle.equals(loginWindow)) {
                portfolioWindow = handle;
                driver.switchTo().window(handle);
                break;
            }
        }

        Assert.assertNotNull(portfolioWindow, "Child window for Riddhesh portfolio should open");
        wait.until(ExpectedConditions.urlContains("riddheshkeniportfolio.netlify.app"));
        Assert.assertTrue(driver.getTitle().contains("Riddhesh Keni"), "Title mismatch: " + driver.getTitle());
        pause();

        // close custom login window and keep portfolio window active
        driver.switchTo().window(loginWindow);
        driver.close();
        driver.switchTo().window(portfolioWindow);
        Assert.assertEquals(driver.getWindowHandles().size(), 1);
        pause();
    }

    @Test(priority = 3)
    public void testNavigationButtonsAndModalOnPortfolio() {
        // navigation(): to, back, forward, refresh
        driver.navigate().to("https://riddheshkeniportfolio.netlify.app/#contact");
        Assert.assertTrue(driver.getCurrentUrl().contains("riddheshkeniportfolio.netlify.app"));
        pause();

        driver.navigate().back();
        pause();
        driver.navigate().forward();
        pause();
        driver.navigate().back();
        pause();
        driver.navigate().refresh();
        wait.until(ExpectedConditions.urlContains("riddheshkeniportfolio.netlify.app"));
        pause();

        // button + click + text: open "WANNA HIRE ME!!!?" modal, verify modal text, then close modal
        WebElement hireBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.nav-cta")));
        hireBtn.click();

        WebElement modalContent = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modalContent")));
        Assert.assertFalse(modalContent.getText().isEmpty(), "Modal content should appear");
        pause();

        WebElement closeModalBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.modal-close")));
        closeModalBtn.click();
        pause();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
