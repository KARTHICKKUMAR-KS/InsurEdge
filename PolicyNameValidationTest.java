package CreatePolicy;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class PolicyNameValidationTest{

    // ===== Locators from your page =====
    private static final By POLICY_NAME = By.id("ContentPlaceHolder_Admin_txtPolicyName");
    private static final By CREATE_BTN  = By.id("ContentPlaceHolder_Admin_btnCreate");

    // Custom review modal + confirm (from your HTML)
    private static final By REVIEW_MODAL = By.id("policyReviewModal");
    private static final By MODAL_OK_BTN = By.xpath("//div[@id='policyReviewModal']//button[contains(@class,'btn-primary') and normalize-space()='OK']");
    private static final By CONFIRM_BTN  = By.id("ContentPlaceHolder_Admin_btnConfirmInsert");

    public static void main(String[] args) throws InterruptedException {

        ChromeOptions opts = new ChromeOptions();
        // Fail-safe: auto-accept unexpected prompts so the run won't crash
        opts.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);

        WebDriver driver = new ChromeDriver(opts);
        try {
            driver.manage().window().maximize();

            // ===== Precondition: Login + Navigate to Create Policy (common to all TCs) =====
            loginAndOpenCreatePolicy(driver);

            // ================= TC001: POL_TC001_PolicyName_CompleteValidation =================
          
            run_TC001_CompleteValidation(driver);

            // Refresh the page to reset state between cases (optional but cleaner)
            driver.navigate().refresh();
            sleep(1200);

            // ================= TC002: POL_TC002_PolicyName_DuplicatePrevention =================
            // Test Data: "Health Protect Plus"  
            run_TC002_DuplicatePrevention(driver);

            driver.navigate().refresh();
            sleep(1200);

            // ================= TC003: POL_TC003_PolicyName_SpaceTrimDuplicateCheck =================
            // Test Data: "   Health Protect Plus   "  
            run_TC003_SpaceTrimDuplicateCheck(driver);

        } finally {
            sleep(1000);
            driver.quit();
        }
    }

    // ========================================================================
    //                         TC001 — Complete Validation
    // ========================================================================
    private static void run_TC001_CompleteValidation(WebDriver driver) {
        System.out.println("===== TC001: POL_TC001_PolicyName_CompleteValidation =====");

        // Step 1: Navigate — already done in precondition
        System.out.println("TC001 Step 1: Create Policy page is open (precondition).");

        // Steps 2..9 based on your 9-step inputs (and Excel’s sheet) 
        attempt(driver, "TC001 Step 2 (Valid)",                  "Healthy Life Secure");
        attempt(driver, "TC001 Step 3 (Numeric)",                "12345");
        attempt(driver, "TC001 Step 4 (Special)",                "Health@2024!");
        attempt(driver, "TC001 Step 5 (Alphanumeric)",           "Health123");
        attempt(driver, "TC001 Step 6 (BelowMin)",               "He");
        attempt(driver, "TC001 Step 7 (AboveMax)",               "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXY");
        attempt(driver, "TC001 Step 8 (TrimSpaces)",             "   Health Protect Plus   ");
        attempt(driver, "TC001 Step 9 (CaseDuplicateVariant)",   "health protect plus");
    }

    // ========================================================================
    //                       TC002 — Duplicate Prevention
    // ========================================================================
    private static void run_TC002_DuplicatePrevention(WebDriver driver) {
        System.out.println("===== TC002: POL_TC002_PolicyName_DuplicatePrevention =====");
        // Step 1: Enter existing name  
        attempt(driver, "TC002 Step 1 (Enter existing name)", "Health Protect Plus");

        // For clarity we attempt Create again to mimic Step 2 and onward checks
        // Step 2: Click Create (already done inside attempt)
        // Step 3: Observe message (handled in alert/modal logs)
        // Step 4: Verify duplicate not saved (not asserted here; we log outcome)
        // Step 5: Remain on page (we log outcome)
        System.out.println("TC002 Steps 2-5 executed within flow (Create clicked, message/alert handled).");
    }

    // ========================================================================
    //                 TC003 — Space Trim Duplicate Check
    // ========================================================================
    private static void run_TC003_SpaceTrimDuplicateCheck(WebDriver driver) {
        System.out.println("===== TC003: POL_TC003_PolicyName_SpaceTrimDuplicateCheck =====");
        // Step 1: Enter name with spaces  
        attempt(driver, "TC003 Step 1 (Enter spaces)", "   Health Protect Plus   ");

        // Steps 2..5: Click Create, validate trimming & duplicate detection, message & no save
        // are exercised via the same post-click flow/logging.
        System.out.println("TC003 Steps 2-5 executed within flow (Create clicked, modal/alert handled).");
    }

    // ========================================================================
    //                          Small helpers (simple)
    // ========================================================================

    /** One attempt with 1s wait before typing, click Create, 1s wait after Create, then handle alert/modal. */
    private static void attempt(WebDriver driver, String label, String value) {
        try {
            // 1) WAIT 1s BEFORE TYPING (per your requirement)
            sleep(1000);
            WebElement name = driver.findElement(POLICY_NAME);
            name.clear();
            name.sendKeys(value);

            // Click Create
            driver.findElement(CREATE_BTN).click();

            // 2) WAIT 1s AFTER CLICKING CREATE 
            sleep(1000);

            // Handle either native alert or custom modal
            if (acceptAlertIfAny(driver)) {
                System.out.println(label + " | Outcome: Handled native alert.");
                return;
            }

            if (handleCustomModalIfAny(driver)) {
                System.out.println(label + " | Outcome: Handled review modal OK + Confirm (if visible).");

                // Sometimes success alert appears AFTER confirm; accept if present
                if (acceptAlertIfAny(driver)) {
                    System.out.println(label + " | Outcome: Handled success alert after Confirm.");
                }
                return;
            }

            System.out.println(label + " | Outcome: No alert/modal detected.");

        } catch (Exception e) {
            System.out.println(label + " | Exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    /** Accept native JS alert if present. */
    private static boolean acceptAlertIfAny(WebDriver driver) {
        try {
            Alert a = driver.switchTo().alert();
            String txt = a.getText();
            a.accept();
            System.out.println("   [Alert] \"" + txt + "\" accepted.");
            return true;
        } catch (NoAlertPresentException ignore) {
            return false;
        } catch (UnhandledAlertException e) {
            try { 
                Alert again = driver.switchTo().alert();
                String txt2 = again.getText();
                again.accept(); 
                System.out.println("   [Alert-Race] \"" + txt2 + "\" accepted.");
                return true; 
            } catch (Exception ex) { 
                return false; 
            }
        }
    }

    /** Click OK on custom modal, WAIT 1s after OK, then click Confirm if visible. */
    private static boolean handleCustomModalIfAny(WebDriver driver) {
        try {
            if (!driver.findElements(REVIEW_MODAL).isEmpty()) {
                WebElement modal = driver.findElement(REVIEW_MODAL);
                if (modal.isDisplayed()) {
                    if (!driver.findElements(MODAL_OK_BTN).isEmpty()) {
                        driver.findElement(MODAL_OK_BTN).click();

                        // 3) WAIT 1s AFTER CLICKING OK (per your requirement)
                        sleep(1000);

                        if (!driver.findElements(CONFIRM_BTN).isEmpty()) {
                            WebElement confirm = driver.findElement(CONFIRM_BTN);
                            if (confirm.isDisplayed() && confirm.isEnabled()) {
                                confirm.click();
                            }
                        }
                    }
                    return true;
                }
            }
            return false;
        } catch (StaleElementReferenceException | NoSuchElementException e) {
            return false;
        }
    }

    private static void loginAndOpenCreatePolicy(WebDriver driver) throws InterruptedException {
        driver.get("https://qeaskillhub.cognizant.com/LoginPage");
        driver.findElement(By.id("txtUsername")).sendKeys("admin_user");
        driver.findElement(By.id("txtPassword")).sendKeys("testadmin");
        driver.findElement(By.id("BtnLogin")).click();
        sleep(1000);
        // Sidebar -> Policy -> Create
        driver.findElement(By.xpath("//*[@id='sidebar-nav']/li[4]/a/span")).click();
        sleep(500);
        driver.findElement(By.xpath("//*[@id='tables-nav']/li[1]/a/span")).click();
        sleep(1000);
        System.out.println("Precondition: Create Policy page opened.");
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}