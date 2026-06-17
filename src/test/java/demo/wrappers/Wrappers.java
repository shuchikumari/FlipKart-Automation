package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.text.NumberFormat;
import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    public static void closeLoginPopup(WebDriver driver) {

        try {
            // Create a short 5-second wait just for the popup check
            WebDriverWait popupWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement closeBtn = popupWait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//div//span[@role='button']")));

            closeBtn.click();

            System.out.println("Login popup closed.");

        } catch (Exception e) {

            System.out.println("Login popup not displayed — continuing.");
        }
    }

    public static void enterText(WebDriver driver, By locator, String text) {

        try {

            WebElement element = driver.findElement(locator);
            element.sendKeys(Keys.CONTROL + "a");
            element.sendKeys(Keys.DELETE);
            element.sendKeys(text);
            element.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            System.out.println("enterText() failed for locator: " + locator);
            e.printStackTrace();

        }
    }

    public static void clickOnElement(WebDriver driver, WebElement element) {

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", element);

    }

    public static void applyStarFilter(WebDriver driver, String starRatingText) {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[(@class ='buvtMR')and contains(text(),'" + starRatingText + "')]")));
        element.click();
    }

    public static int countItemsByMaxRating(WebDriver driver, double maxRating) {

        List<WebElement> ratingsByPopularity = driver
                .findElements(By.xpath("//div[contains(@class,'jIjQ8S')]//div[contains(@class,'MKiFS6')]"));

        int count = 0;

        for (WebElement ratingByPopularity : ratingsByPopularity) {

            String ratingText = ratingByPopularity.getText().trim();

            System.out.println("Rating found: " + ratingText);

            // Skip empty strings — some cards may have no rating displayed
            if (ratingText.isEmpty())
                continue;

            try {

                double rating = Double.parseDouble(ratingText);

                if (rating <= maxRating) {
                    count++;

                } else {

                    System.out.println("Rating " + rating + " is above threshold — skipping.");
                }
            }

            catch (NumberFormatException e) {
                // If text is not a valid number (e.g. "New", "—"), skip this element
                System.out.println("Skipping non-numeric rating: " + ratingText);
            }
        }

        return count;
    }

    public static void checkBoxButton(WebDriver driver , String checkBoxbuttontext){

        WebElement element = driver.findElement(By.xpath("//div[(@class ='buvtMR')and contains(text(),'" +checkBoxbuttontext+ "')]"));
        element.click();
    }

    public static Boolean printItemsWithDiscountIphone(WebDriver driver, By locator, int discount) {

        Boolean success;

        try {

            HashMap<String, String> iphoneTitleDiscountMap = new HashMap<>(); // for storing title and discount
                                                                              // percentage

            List<WebElement> discountPercentageList = driver.findElements(locator);

            for (WebElement productRow : discountPercentageList) {

                String discountPercent = productRow.getText();

                int discountValue = Integer.parseInt(discountPercent.replaceAll("[^\\d]", "")); // [^0=9]-> only gives
                                                                                                // digit

                if (discountValue > discount) {

                    String iphoneTitle = driver.findElement(By.xpath(
                            "//span[contains(text(),'% off')]/ancestor::div[@class ='ZFwe0M row']//div[@class ='RG5Slk']"))
                            .getText();
                    iphoneTitleDiscountMap.put(discountPercent, iphoneTitle);
                }
            }

            for (Map.Entry<String, String> iphoneTitleDiscounts : iphoneTitleDiscountMap.entrySet()) {

                System.out.println("Iphone discount percentage :" + iphoneTitleDiscounts.getKey() + "and its title :"
                        + iphoneTitleDiscounts.getValue());
            }

            success = true;

        } catch (Exception e) {

            System.out.println("Exception Occured");
            e.printStackTrace();
            success = false;
        }

        return success;

    }


    public static Boolean printTitleAndImageUrlOfCoffeeMug(WebDriver driver, By locator) {

        Boolean status;

        try {

            // get all review-count elements on the page (40 coffee mugs)
            List<WebElement> userReviewElements = driver.findElements(locator);

            // collect every review count into a List
           
            List<Integer> userReviewCountList = new ArrayList<>();

            for (WebElement userReviewElement : userReviewElements) {

                int userReview = Integer.parseInt(
                    userReviewElement.getText().replaceAll("[^\\d]", "")
                );

                userReviewCountList.add(userReview);
                
            }

            // sort the list in descending order 
            Collections.sort(userReviewCountList, Collections.reverseOrder());
            System.out.println(userReviewCountList); // e.g. [2000, 1245, 561, 4, 4]
            //  notice "4" can appear twice now — both mugs are preserved

            // number formatter for comma style, e.g. 2000 -> "2,000"
            NumberFormat numberFormat = NumberFormat.getInstance(Locale.US);

            // We still use a Map to store final results
            // (LinkedHashMap keeps insertion order)
            LinkedHashMap<String, String> productDetailsMap = new LinkedHashMap<>();

            int productCount = 0; 

            int i = 0;
            while (i < userReviewCountList.size() && productCount < 5) {

                // format this number the way Flipkart displays it, e.g. "(4)"
                String formattedUserReviewCount =
                    "(" + numberFormat.format(userReviewCountList.get(i)) + ")";

                List<WebElement> webElementList = driver.findElements(
                    By.xpath("//div[contains(@class,'RGLWAk')]" +
                             "//span[contains(text(),'" + formattedUserReviewCount + "')]" +
                             "/../..//a[@class='pIpigb']")
                );

                if (webElementList.isEmpty()) {
                    System.out.println("No product found for review count: " + formattedUserReviewCount);
                    i++;
                    continue;
                }

                for (WebElement productElement : webElementList) {

                    if (productCount >= 5) break; // stop once we have 5 products

                    String productTitle = productElement.getText();

                    String productImgUrl = productElement
                        .findElement(By.xpath("./ancestor::div[contains(@class,'RGLWAk')]"))
                        .findElement(By.xpath(".//img[@class='UCc1lI']"))
                        .getAttribute("src");

                    
                    productDetailsMap.put(productTitle + " #" + productCount, productImgUrl);

                    System.out.println("Product " + (productCount + 1) + ": " + productTitle);
                    System.out.println("Image URL: " + productImgUrl);

                    productCount++; 

               
            }
             i++; // move to the next review count in the sorted list
        }

            status = true;
        

        }catch (Exception e) {
            System.out.println("Exception Occured");
            e.printStackTrace();
            status = false;
        }

        return status; 
    }
}

     
    










