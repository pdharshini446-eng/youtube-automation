package demo;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import demo.utils.ExcelDataProvider;

public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */
                @Test
                public void testCase01(){
                        driver.get("https://www.youtube.com/");
                        String url = driver.getCurrentUrl();
                        Assert.assertTrue(url.contains("youtube"),"URL verification failed");    
                        WebElement aboutLink = driver.findElement(By.xpath("//a[text()='About']"));
                        aboutLink.click();
                        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                        wait.until(ExpectedConditions.urlContains("https://about.youtube/"));

                        WebElement aboutDesc = driver.findElement(By.xpath("//p[@class='glue-subheadline glue-spacer-2-top glue-body--large']"));
                        System.out.println("About description: " + aboutDesc.getText());
                }

       @Test
        public void testCase02() {
        driver.get("https://www.youtube.com/");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement moviesTab = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//yt-formatted-string[text()='Movies & TV']"))
        );
        moviesTab.click();


        while (true) {
        try {
                // Try to locate a clickable Next button
                WebElement nextButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[@aria-label='Next' and @aria-disabled='false']")));

                // If found and visible, click it
                if (nextButton.isDisplayed() && nextButton.isEnabled()) {
                        nextButton.click();
                        System.out.println("Clicked Next button");
                } else {
                        break; // Exit loop if not interactable
                }

                } catch (Exception e) {
                        System.out.println("No more Next button visible");
                        break;
                }
        }

                WebElement rightmostMovie = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.xpath("(//ytd-grid-movie-renderer)[last()]"))
                );

                String movieGenre = rightmostMovie.findElement(By.xpath(".//span[contains(@class,'grid-movie-renderer-metadata')]")).getText();

                System.out.println("Genre: " + movieGenre);

                SoftAssert softAssert = new SoftAssert();
                softAssert.assertTrue(!movieGenre.isEmpty(), "Genre metadata is missing!");

                var badges = rightmostMovie.findElements(By.xpath(".//div[contains(@class,'ytBadgeShapeText')]"));

                List<String> badgeTexts = new ArrayList<>();
                for (WebElement badge : badges) {
                String text = badge.getText().trim();
                        if (!text.isEmpty()) {
                                badgeTexts.add(text);
                        }
                }

                System.out.println("Collected badges: " + badgeTexts);

                boolean hasRating = badgeTexts.stream().anyMatch(b -> b.contains("U") || b.equals("A"));
                softAssert.assertTrue(hasRating, "No U/A or A rating found!");
                softAssert.assertAll();
        }

        @Test
        public void testCase03() {
                driver.get("https://www.youtube.com/");

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                WebElement musicTab = wait.until(
                        ExpectedConditions.elementToBeClickable(By.xpath("//yt-formatted-string[text()='Music']")));
                musicTab.click();

                WebElement songsElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("(//div[@class='style-scope ytd-rich-shelf-renderer'])[1]//ytd-rich-item-renderer[last()]//*[contains(text(),'songs')]")));

                String songsText = songsElement.getText();
                System.out.println("Songs text: " + songsText);

                int songCount = Integer.parseInt(songsText.replaceAll("[^0-9]", ""));

                SoftAssert softAssert = new SoftAssert();
                softAssert.assertTrue(songCount >= 50, "Song count is not greater than 50!");
                softAssert.assertAll();
        }

        @Test
        public void testCase04() throws InterruptedException{
                driver.get("https://www.youtube.com/");

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                WebElement showMore = wait.until(
                        ExpectedConditions.elementToBeClickable(By.xpath("//yt-formatted-string[text()='Show more']")));
                showMore.click();

                WebElement newsBtn = driver.findElement(By.xpath("//yt-formatted-string[text()='News']"));
                newsBtn.click();

                Thread.sleep(3000);

                for (int i = 1; i <= 3; i++) {
                        WebElement card = driver.findElement(
                                By.xpath("(//div[@class='style-scope ytd-rich-shelf-renderer']//ytd-post-renderer)[" + i + "]")
                );

                String author  = card.findElement(By.xpath(".//*[@id='author-text']")).getText();
                String content = card.findElement(By.xpath(".//yt-formatted-string[@id='content-text']//span")).getText();
                String likes   = card.findElement(By.xpath(".//*[@id='vote-count-middle']")).getText();

                System.out.println("Card " + i + " Author: " + author);
                System.out.println("Card " + i + " Content: " + content);
                System.out.println("Card " + i + " Likes: " + likes);
                }
        }

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        @BeforeTest
        public void startBrowser() {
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

                driver.manage().window().maximize();
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}