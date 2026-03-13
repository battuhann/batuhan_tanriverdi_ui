package com.insider.pages;

import com.insider.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage extends BasePage {

    @FindBy(id = "wt-cli-accept-all-btn")
    private WebElement acceptCookiesBtn;

    @FindBy(css = "nav")
    private WebElement navigationBar;

    @FindBy(css = "footer")
    private WebElement footer;

    public boolean isHomePageOpened() {
        wait.until(ExpectedConditions.urlContains("insiderone.com"));
        wait.until(ExpectedConditions.not(ExpectedConditions.titleIs("")));
        return driver.getCurrentUrl().contains("insiderone.com");
    }

    public void acceptCookies() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(acceptCookiesBtn)).click();
        } catch (Exception ignored) {
        }
    }

    public boolean areMainBlocksLoaded() {
        return isDisplayedWithWait(navigationBar) && isDisplayedWithWait(footer);
    }
}