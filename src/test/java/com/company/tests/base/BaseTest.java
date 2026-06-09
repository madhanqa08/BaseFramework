package com.company.tests.base;
import com.appscrip.framework.bugmanager.BugHistoryManager;
import com.appscrip.framework.config.ConfigManager;
import com.appscrip.framework.notifications.EmailService;
import com.appscrip.framework.pages.LoginPage;
import com.appscrip.framework.validators.ValidateConfi;
import com.company.tests.listeners.TestListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.annotations.*;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
@Listeners(TestListener.class)
public class BaseTest
{
    private final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();
    public LoginPage loginPage;
    public static final Logger log = LogManager.getLogger(BaseTest.class);
    BugHistoryManager failedBugHistoryManager = new BugHistoryManager();
    public WebDriver getDriver()
    {
        return tlDriver.get();
    }
    public WebDriver initialize()
    {
        String browser = ConfigManager.get("browser");
        WebDriver driver;
        ChromeOptions chromeOptions = new ChromeOptions();
        FirefoxOptions firefoxOptions = new FirefoxOptions();
        EdgeOptions edgeOptions = new EdgeOptions();
        boolean headless = ConfigManager.getBoolean("headless");

        if (browser.equalsIgnoreCase("chrome"))
        {
            if (headless)
            {
                chromeOptions.addArguments("--headless=new");
            }
            driver = new ChromeDriver(chromeOptions);
        }
        else if (browser.equalsIgnoreCase("edge"))
        {
            if (headless)
            {
                edgeOptions.addArguments("--headless=new");
            }
            driver = new EdgeDriver(edgeOptions);
        }
        else if(browser.equalsIgnoreCase("safari"))
        {
            driver = new SafariDriver();
        }
        else if (browser.equalsIgnoreCase("firefox"))
        {
            if (headless)
            {
                firefoxOptions.addArguments("--headless=new");
            }
            driver = new FirefoxDriver(firefoxOptions);
        }
        else
        {
            throw new RuntimeException("Unsupported browser: " + browser);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigManager.getInt("implicit.wait")));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.getInt("page.load.timeout")));
        driver.manage().window().maximize();
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void launchApplication() throws IOException
    {
        tlDriver.set(initialize());
        loginPage = new LoginPage(getDriver());
        loginPage.load_url(ConfigManager.get("source.url"));
        log.info("WebDriver initialized on the browser");
    }

    @BeforeSuite
    public void shareHistorytoPermanentdatabase()
    {
        ValidateConfi.validate();
        AtomicBoolean running = new AtomicBoolean(true);
        Thread timerThread = new Thread(() -> {
            long start = System.currentTimeMillis();

            while (running.get()) {
                long seconds = (System.currentTimeMillis() - start) / 1000;

                System.out.print("\rMoving bug history... " + seconds + " sec");

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}
            }
        });
        timerThread.start();
        failedBugHistoryManager.moveFailedBugsToPermanentTable();
        running.set(false);
        System.out.println("\nBug history migration is in progress");
    }

    @AfterSuite
    public void endup()
    {
        String emailNotification = ConfigManager.get("email.service");
        if(emailNotification.equalsIgnoreCase("true"))
        {
            String reportPath = System.getProperty("user.dir") + "/reports/index.html";
            String body = """
                Hi Team,

                Automation execution is completed.
                Please find the attached report.

                Regards,
                YOUR_NAME""";
            EmailService.sendMailWithReport(body, reportPath);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void quit() {
        if (getDriver() != null)
        {
            getDriver().quit();
            tlDriver.remove();
            log.info("Driver quit successfully");
        }
    }
}