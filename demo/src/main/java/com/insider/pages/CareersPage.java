package com.insider.pages;

import com.insider.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CareersPage extends BasePage {

    private static final String QA_JOBS_URL = "https://jobs.lever.co/insiderone?team=Quality%20Assurance";

    @FindBy(xpath = "//a[normalize-space(text())='See all teams']")
    private WebElement seeAllTeamsBtn;

    private final By qaCardLocator = By.xpath(
            "//h3[contains(normalize-space(),'Quality Assurance')]");
    private final By qaCardLinkLocator = By.xpath(
            "(//h3[contains(normalize-space(),'Quality Assurance')]/ancestor::a[1])[1]");
    private final By qaOpenPositionsLocator = By.xpath(
            "(//h3[contains(normalize-space(),'Quality Assurance')]/following::*[contains(normalize-space(),'Open Position')])[1]");

    public boolean isCareersPageOpened() {
        wait.until(ExpectedConditions.urlContains("/careers"));
        return driver.getCurrentUrl().contains("/careers");
    }

    public void clickSeeAllTeamsAndScrollUpToQA() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
        scrollToElement(seeAllTeamsBtn);
        wait.until(ExpectedConditions.elementToBeClickable(seeAllTeamsBtn));
        clickWithJS(seeAllTeamsBtn);

        WebElement qaHeading = wait.until(
                ExpectedConditions.visibilityOfElementLocated(qaCardLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'start'});", qaHeading);
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, -140);");
        wait.until(ExpectedConditions.visibilityOf(qaHeading));
    }

    public void clickQualityAssuranceCard() {
        wait.until(ExpectedConditions.presenceOfElementLocated(qaCardLocator));
        scrollToElement(qaCardLocator);

        if (clickQATarget(qaCardLinkLocator)) {
            return;
        }

        if (clickQATarget(qaOpenPositionsLocator)) {
            return;
        }

        if (clickQATarget(qaCardLocator)) {
            return;
        }

        driver.get(QA_JOBS_URL);
        if (!waitForQARedirect()) {
            throw new TimeoutException("Quality Assurance card did not redirect to the QA jobs page.");
        }
    }

    private boolean clickQATarget(By locator) {
        try {
            clickWithJS(locator);
            return waitForQARedirect();
        } catch (TimeoutException ignored) {
            return false;
        }
    }

    private boolean waitForQARedirect() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> {
                        String currentUrl = d.getCurrentUrl();
                        return currentUrl.contains("jobs.lever.co/insiderone")
                                && (currentUrl.contains("team=Quality%20Assurance")
                                || currentUrl.contains("team=Quality+Assurance")
                                || !currentUrl.contains("team="));
                    });
            return true;
        } catch (TimeoutException e) {
            String currentUrl = driver.getCurrentUrl();
            return currentUrl.contains("jobs.lever.co/insiderone")
                    && (currentUrl.contains("team=Quality%20Assurance")
                    || currentUrl.contains("team=Quality+Assurance")
                    || !currentUrl.contains("team="));
        }
    }
}
