package Testcase;
 
import java.io.FileInputStream;

import java.io.IOException;
 
import org.apache.poi.ss.usermodel.*;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.openqa.selenium.By;

import org.openqa.selenium.WebDriver;

import org.testng.annotations.*;
 
import Common.Browser_factory;

import Elements.login_page;

import Common.Screenshot;
 
import com.aventstack.extentreports.*;

import Common.report;
 
 
public class ExcelDataProvider {

    WebDriver driver;

    login_page loginPage;

    String url;
 
    ExtentReports extent;

    ExtentTest test;
 
 
    @BeforeClass

    public void init() {

    	extent = report.getReportInstance();

        Browser_factory browserFactory = new Browser_factory();

        driver = browserFactory.launchBrowser("chrome"); // or "edge"

        loginPage = new login_page(driver);

        url = driver.getCurrentUrl();

    }
 
    @Test

    public void testLogin() throws IOException, InterruptedException {

        String excelFilePath = "C:\\Users\\gudla.sanja\\eclipse-workspace\\Project\\test-data\\testcases.xlsx";

        FileInputStream fis = new FileInputStream(excelFilePath);
 
        try (Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
 
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {

                Row row = sheet.getRow(rowIndex);

                if (row == null) continue;
 
                String username = row.getCell(0).getStringCellValue();

                String password = row.getCell(1).getStringCellValue();
 
                test = extent.createTest("Login Test - " + username);
 
                loginPage.enterUserName(username);

                loginPage.enterPassword(password);

                loginPage.clickLoginButton();
 
                Thread.sleep(2000); // Wait for page to respond
 
                // Check for invalid login using error message container

                boolean isErrorVisible = driver.findElements(By.className("error-message-container")).size() > 0;

                if (isErrorVisible) {

                	Screenshot.captureScreenshot(driver, "InvalidLogin_" + username);

                	test.fail("Login failed for user: " + username);

                }
 
                else {

                    test.pass("Login successful for user: " + username);

                }
 
 
                driver.navigate().to(url); // Reset for next test

            }

        }

    }
 
    @AfterClass

    public void tearDown() {

    	extent.flush(); 

        if (driver != null) {

            driver.quit();

        }

    }

}

 