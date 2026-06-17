package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;
import dev.failsafe.internal.util.Assert;


public class TestCases {
    ChromeDriver driver;
    WebDriverWait wait; 

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */

    

    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.manage().window().maximize();
    }

    @Test
    public void testCase01()  throws InterruptedException {

        System.out.println("Start testCase01");

        //Opening the Flipkart Url
        driver.get("http://www.flipkart.com/");

        Thread.sleep(2000);

        Wrappers.closeLoginPopup(driver);

        Wrappers.enterText(driver, By.xpath("//input[@title='Search for Products, Brands and More' and not(@readonly)]"), "Washing Machine");
        
        Thread.sleep(3000);

        //Sorting By Popularity
        
        WebElement popularityButton = driver.findElement(By.xpath("//div[text()='Popularity']"));
        wait.until(ExpectedConditions.elementToBeClickable(popularityButton));
        popularityButton.click();
        
        Thread.sleep(1000);
        
        int count = Wrappers.countItemsByMaxRating(driver, 4.0);

        System.out.println("Total items with rating <= 4 stars: " + count);
        System.out.println("End testCase01");     
        
    }
    
    @Test
    public void testCase02() throws InterruptedException{

        System.out.println("Start testCase02");

        // driver.get("http://www.flipkart.com/");
        // Thread.sleep(2000);
        
        // Wrappers.closeLoginPopup(driver);


        Wrappers.enterText(driver, By.xpath("//input[@title='Search for products, brands and more' and not(@readonly)]"), "iPhone");
        Thread.sleep(2000);

        Wrappers.printItemsWithDiscountIphone(driver, By.xpath("//span[contains(text(),'% off')]") , 17);
        
        System.out.println("End testCase02");
    }

    @Test
    public void testCase03() throws InterruptedException{

        System.out.println("Start testCase03");

        // driver.get("http://www.flipkart.com/");
        Wrappers.enterText(driver, By.xpath("//input[@title='Search for products, brands and more' and not(@readonly)]"), "Coffee Mug");
        Thread.sleep(2000);

        Wrappers.checkBoxButton(driver, "4");
        Thread.sleep(2000);

        Wrappers.printTitleAndImageUrlOfCoffeeMug(driver , By.xpath("//span[@class ='PvbNMB']"));
        System.out.println("End testCase03");
    }
        

    

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
}