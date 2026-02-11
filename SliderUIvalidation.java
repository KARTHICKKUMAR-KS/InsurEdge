package CreatePolicy;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class SliderUIvalidation {

    public static void main(String[] args) throws InterruptedException {

        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        try {
            // ---- 1) Login ----
            driver.get("https://qeaskillhub.cognizant.com/LoginPage");
            driver.findElement(By.id("txtUsername")).sendKeys("admin_user");
            driver.findElement(By.id("txtPassword")).sendKeys("testadmin");
            driver.findElement(By.id("BtnLogin")).click();

            // ---- 2) Navigate to Policy -> Create Policy ----
            driver.findElement(By.xpath("//*[@id='sidebar-nav']/li[4]/a/span")).click();
            Thread.sleep(800);
            driver.findElement(By.xpath("//*[@id='tables-nav']/li[1]/a/span")).click();
            Thread.sleep(1500);

            // ---- Locators from YOUR HTML ----
            By lblTenure     = By.xpath("//label[normalize-space()='Tenure (Years)']");
            By sldTenure     = By.id("ContentPlaceHolder_Admin_sliderTenure");
            By tenureValue   = By.id("tenureValue");

            // ---- Task 1: Label presence above slider ----
            WebElement label = driver.findElement(lblTenure);
            if (label.isDisplayed()) {
                System.out.println("PASS: 'Tenure (Years)' label is displayed above the slider");
            } else {
                System.out.println("FAIL: 'Tenure (Years)' label is NOT displayed");
            }

            // ---- Task 2: Slider and value display visibility/enabled ----
            WebElement slider = driver.findElement(sldTenure);
            WebElement value  = driver.findElement(tenureValue);

            if (slider.isDisplayed()) System.out.println("PASS: Slider is visible");
            else                      System.out.println("FAIL: Slider is NOT visible");

            if (slider.isEnabled())   System.out.println("PASS: Slider is enabled");
            else                      System.out.println("FAIL: Slider is NOT enabled");

            if (value.isDisplayed())  System.out.println("PASS: Value display is visible");
            else                      System.out.println("FAIL: Value display is NOT visible");

            // ---- Helper: read integer from #tenureValue ----
            java.util.function.Supplier<Integer> readShown = () -> {
                try { return Integer.parseInt(value.getText().trim()); }
                catch (Exception e) { return null; }
            };

            // ---- Task 2 (range): Move to MIN = 0 ----
            // Because it's input[type=range], set via JS to be exact & instant.
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value=0; arguments[0].dispatchEvent(new Event('input'));",
                slider
            );
            Thread.sleep(300);
            Integer vMin = readShown.get();
            if (vMin != null && vMin == 0)
                System.out.println("PASS: Slider set to MIN 0; display shows 0");
            else
                System.out.println("FAIL: MIN expected 0; actual: " + vMin);

            // ---- Move to MAX = 30 ----
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value=30; arguments[0].dispatchEvent(new Event('input'));",
                slider
            );
            Thread.sleep(300);
            Integer vMax = readShown.get();
            if (vMax != null && vMax == 30)
                System.out.println("PASS: Slider set to MAX 30; display shows 30");
            else
                System.out.println("FAIL: MAX expected 30; actual: " + vMax);

            // ---- Step = 1 check (keyboard nudge) ----
            slider.click();
            Thread.sleep(200);
            // Nudge left once -> expect value decrease by 1 (if not already at 0)
            Integer before = readShown.get();
            if (before != null && before > 0) {
                slider.sendKeys(Keys.ARROW_LEFT);
                Thread.sleep(250);
                Integer after = readShown.get();
                if (after != null && after == (before - 1))
                    System.out.println("PASS: Step size verified as 1 ( " + before + " -> " + after + " )");
                else
                    System.out.println("FAIL: Expected " + (before - 1) + " after one step; actual: " + after);
            } else {
                System.out.println("INFO: At minimum value; skipping LEFT step check");
            }

            // ---- Task 3: Basic alignment (value should be near the slider vertically) ----
            int sliderBottom = slider.getLocation().getY() + slider.getSize().getHeight();
            int valueTop     = value.getLocation().getY();
            int gap = Math.abs(valueTop - sliderBottom);

            if (gap <= 60)
                System.out.println("PASS: Value display is aligned near the slider (gap=" + gap + "px)");
            else
                System.out.println("FAIL: Value display seems far from slider (gap=" + gap + "px)");

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }
}