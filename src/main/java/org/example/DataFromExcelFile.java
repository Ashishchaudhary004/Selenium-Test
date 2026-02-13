package org.example;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;

public class DataFromExcelFile {
    public static void main(String[] args) throws IOException, InterruptedException {
        Log.info("Starting Selenium Excel Data Driven Test");
        Log.info("Initializing Chrome Driver...");
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        String url = "https://demoqa.com/automation-practice-form";
        Log.info("Navigating to URL: " + url);
        driver.get(url);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        String excelPath = "resources/data.xlsx";
        Log.info("Loading Excel file from path: " + excelPath);

        File file = new File(excelPath);
        FileInputStream fis = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fis);
        XSSFSheet sheet = workbook.getSheetAt(0);
        DataFormatter formatter = new DataFormatter();
        int rowCount = sheet.getLastRowNum();
        Log.info("Total rows found in Excel: " + rowCount);
        for (int i = 0; i <= rowCount; i++) {
            XSSFRow row = sheet.getRow(i);
            if (row == null) {
                Log.info("Row " + i + " is empty. Skipping...");
                continue;
            }

            // Extract data
            String firstNameVal = formatter.formatCellValue(row.getCell(0));
            String lastNameVal = formatter.formatCellValue(row.getCell(1));
            String emailVal = formatter.formatCellValue(row.getCell(2));

            Log.info("Processing Record " + (i + 1) + ": " + firstNameVal + " " + lastNameVal);

            // Fill form
            driver.findElement(By.id("firstName")).sendKeys(firstNameVal);
            driver.findElement(By.id("lastName")).sendKeys(lastNameVal);
            driver.findElement(By.id("userEmail")).sendKeys(emailVal);

            WebElement genderMale = driver.findElement(By.xpath("//label[text()='Male']"));
            js.executeScript("arguments[0].scrollIntoView(true);", genderMale);
            genderMale.click();

            driver.findElement(By.id("userNumber")).sendKeys("1234567890");

            WebElement submitBtn = driver.findElement(By.id("submit"));
            js.executeScript("arguments[0].scrollIntoView(true);", submitBtn);
            js.executeScript("arguments[0].click();", submitBtn);

            Thread.sleep(3000);
            // Handle Modal
            WebElement closeBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("closeLargeModal")));
            // REPLACED System.out.println with Log.info
            Log.info("Successfully submitted form for: " + firstNameVal + " " + lastNameVal);
            js.executeScript("arguments[0].click();", closeBtn);
            wait.until(ExpectedConditions.invisibilityOf(closeBtn));
            driver.navigate().refresh();
        }
        workbook.close();
        fis.close();
        driver.quit();

        Log.info("Test execution finished. Browser closed and resources released.");
    }
}