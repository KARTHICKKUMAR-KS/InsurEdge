package CreatePolicy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

public class MainCategoryUIValidation {

    public static void main(String[] args) throws InterruptedException {


        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();

        driver.get("https://qeaskillhub.cognizant.com/LoginPage");
        driver.findElement(By.id("txtUsername")).sendKeys("admin_user");
        driver.findElement(By.id("txtPassword")).sendKeys("testadmin");
        driver.findElement(By.id("BtnLogin")).click();
        
        driver.findElement(By.xpath("//*[@id=\"sidebar-nav\"]/li[4]/a/span")).click();
        Thread.sleep(1000);
        
        driver.findElement(By.xpath("//*[@id=\"tables-nav\"]/li[1]/a/span")).click();	
        
        Thread.sleep(2000);

       
         //Task 1: Validate label 'Main Category' is present
        
        WebElement label = driver.findElement(By.xpath("//label[text()='Main Category']"));

        if (label.isDisplayed()) {
            System.out.println("PASS: 'Main Category' label is displayed");
        } else {
            System.out.println("FAIL: 'Main Category' label is not displayed");
        }


         //Task 2: Validate default option

        WebElement dropdown = driver.findElement(By.id("ContentPlaceHolder_Admin_ddlMainCategory"));
        Select select = new Select(dropdown);

        String defaultValue = select.getFirstSelectedOption().getText();

        if (defaultValue.equals("-- Select Main Category --")) {
            System.out.println("PASS: Default value is '-- Select Main Category --'");
        } else {
            System.out.println("FAIL: Default value is '" + defaultValue + "'");
        }

        //Task 3: Validate dropdown is enabled and clickable

        if (dropdown.isEnabled()) {
            System.out.println("PASS: Main Category dropdown is enabled");
        } else {
            System.out.println("FAIL: Main Category dropdown is disabled");
        }

        dropdown.click();
        Thread.sleep(1000);

         //Task 4: Validate dropdown options

        List<WebElement> options = select.getOptions();

        boolean term = false, travel = false, life = false, personal = false;

        for (WebElement option : options) {
            String text = option.getText();

            if (text.equals("Term")) term = true;
            if (text.equals("Travel Insurance")) travel = true;
            if (text.equals("Life")) life = true;
            if (text.equals("Personal Accident Insurance")) personal = true;
        }

        if (term && travel && life && personal) {
            System.out.println("PASS: All expected categories are present");
        } else {
            System.out.println("FAIL: Missing categories in dropdown");
        }

        driver.quit();
    }
}

	
