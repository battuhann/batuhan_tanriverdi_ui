package com.insider.pages;

import com.insider.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class JobsListPage extends BasePage {

    private static final String JOBS_BASE_URL = "https://jobs.lever.co/insiderone";
    private static final By JOBS_SECTION_LOCATOR = By.cssSelector(".postings-wrapper");
    private static final By JOB_POSTING_LOCATOR = By.cssSelector(".posting");
    private static final By JOB_TITLE_LOCATOR = By.cssSelector("h5[data-qa='posting-name']");
    private static final By JOB_DEPARTMENT_LOCATOR = By.xpath(
            "//div[contains(@class,'posting-category-title') and contains(@class,'large-category-label')]");
    private static final By JOB_LOCATION_LOCATOR = By.cssSelector("span.sort-by-location.posting-category.location");
    private static final By APPLY_BUTTON_LOCATOR = By.cssSelector("a.posting-btn-submit");

    private Set<String> windowHandlesBeforeClick = new HashSet<>();
    private String urlBeforeRoleClick;

    public void filterByLocation(String location) {
        navigateWithFilters(normalizeLocationFilter(location), null);
        waitForJobsToLoad();
    }

    public void filterByDepartment(String department) {
        navigateWithFilters(null, normalizeDepartmentFilter(department));
        waitForJobsToLoad();
    }

    private void navigateWithFilters(String location, String department) {
        Map<String, String> currentQueryParams = getCurrentQueryParams();
        Map<String, String> queryParams = new LinkedHashMap<>();

        if (currentQueryParams.containsKey("team")) {
            queryParams.put("team", currentQueryParams.get("team"));
        }

        if (currentQueryParams.containsKey("location")) {
            queryParams.put("location", currentQueryParams.get("location"));
        }

        if (location != null) {
            queryParams.put("location", location);
        }

        if (department != null) {
            queryParams.put("team", department);
        }

        String targetUrl = buildJobsUrl(queryParams);
        if (!driver.getCurrentUrl().equals(targetUrl)) {
            driver.get(targetUrl);
        }
    }

    private void waitForJobsToLoad() {
        WebDriverWait jobsWait = new WebDriverWait(driver, Duration.ofSeconds(30));
        jobsWait.until(ExpectedConditions.urlContains("jobs.lever.co/insiderone"));
        jobsWait.until(ExpectedConditions.visibilityOfElementLocated(JOBS_SECTION_LOCATOR));
        jobsWait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                JOB_POSTING_LOCATOR, 0));
    }

    public boolean isJobsListPresent() {
        try {
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                    JOB_POSTING_LOCATOR, 0));
            return !driver.findElements(JOB_POSTING_LOCATOR).isEmpty();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean allDepartmentsContain(String keyword) {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(JOB_POSTING_LOCATOR, 0));
        List<WebElement> sectionHeaders = driver.findElements(JOB_DEPARTMENT_LOCATOR);
        List<String> texts = new ArrayList<>();
        for (WebElement el : sectionHeaders) {
            String t = el.getText();
            if (t != null && !t.isBlank()) {
                texts.add(t);
            }
        }
        if (texts.isEmpty()) {
            List<WebElement> postings = driver.findElements(JOB_POSTING_LOCATOR);
            for (WebElement p : postings) {
                if (!p.getText().toLowerCase(Locale.ENGLISH).contains(keyword.toLowerCase(Locale.ENGLISH))) {
                    return false;
                }
            }
            return !postings.isEmpty();
        }
        for (String text : texts) {
            if (!text.toLowerCase(Locale.ENGLISH).contains(keyword.toLowerCase(Locale.ENGLISH))) {
                return false;
            }
        }
        return true;
    }

    public boolean allPositionsContain(String keyword) {
        wait.until(ExpectedConditions.presenceOfElementLocated(JOB_TITLE_LOCATOR));
        List<String> titles = getTexts(JOB_TITLE_LOCATOR);
        String keywordLower = keyword.toLowerCase(Locale.ENGLISH);
        boolean isQA = keywordLower.contains("quality assurance");
        return !titles.isEmpty() && titles.stream()
                .allMatch(text -> {
                    String lower = text.toLowerCase(Locale.ENGLISH);
                    return lower.contains(keywordLower)
                            || (isQA && lower.contains("qa"));
                });
    }

    public boolean allLocationsContain(String keyword) {
        wait.until(ExpectedConditions.presenceOfElementLocated(JOB_LOCATION_LOCATOR));
        List<String> locations = getTexts(JOB_LOCATION_LOCATOR);
        String[] parts = keyword.toLowerCase(Locale.ENGLISH).split("[,\\s]+");
        return !locations.isEmpty() && locations.stream()
                .allMatch(text -> {
                    String lower = text.toLowerCase(Locale.ENGLISH);
                    for (String part : parts) {
                        if (!part.isBlank() && lower.contains(part)) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    private List<String> getTexts(By locator) {
        return driver.findElements(locator).stream()
                .map(WebElement::getText)
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
    }

    public void clickViewRole(int index) {
        windowHandlesBeforeClick = new HashSet<>(driver.getWindowHandles());
        urlBeforeRoleClick = driver.getCurrentUrl();

        List<WebElement> currentJobs = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                JOB_POSTING_LOCATOR, index)).stream().collect(Collectors.toList());
        WebElement job = currentJobs.get(index);
        scrollToElement(job);
        WebElement viewRoleBtn = wait.until(ExpectedConditions.elementToBeClickable(
                job.findElement(APPLY_BUTTON_LOCATOR)));
        clickWithJS(viewRoleBtn);
    }

    public boolean isOnLeverApplicationPage() {
        WebDriverWait redirectWait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            redirectWait.until(d -> {
                Set<String> currentHandles = new HashSet<>(d.getWindowHandles());
                currentHandles.removeAll(windowHandlesBeforeClick);
                return !currentHandles.isEmpty() || !d.getCurrentUrl().equals(urlBeforeRoleClick);
            });
        } catch (TimeoutException ignored) {
        }

        switchToNewWindowIfNeeded();

        try {
            redirectWait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("jobs.lever.co/insiderone/"),
                    ExpectedConditions.presenceOfElementLocated(By.cssSelector(".posting-page, .application-page, .application-form"))
            ));
            return driver.getCurrentUrl().contains("jobs.lever.co/insiderone/");
        } catch (TimeoutException e) {
            return driver.getCurrentUrl().contains("jobs.lever.co/insiderone/");
        }
    }

    private void switchToNewWindowIfNeeded() {
        Set<String> newHandles = new HashSet<>(driver.getWindowHandles());
        newHandles.removeAll(windowHandlesBeforeClick);

        if (!newHandles.isEmpty()) {
            driver.switchTo().window(newHandles.iterator().next());
        }
    }

    private Map<String, String> getCurrentQueryParams() {
        Map<String, String> queryParams = new LinkedHashMap<>();

        try {
            String query = URI.create(driver.getCurrentUrl()).getQuery();
            if (query == null || query.isBlank()) {
                return queryParams;
            }

            for (String param : query.split("&")) {
                if (param.isBlank()) {
                    continue;
                }

                String[] parts = param.split("=", 2);
                String key = parts[0];
                String value = parts.length > 1 ? parts[1].replace("+", " ") : "";
                queryParams.put(key, java.net.URLDecoder.decode(value, StandardCharsets.UTF_8));
            }
        } catch (Exception ignored) {
        }

        return queryParams;
    }

    private String buildJobsUrl(Map<String, String> queryParams) {
        if (queryParams.isEmpty()) {
            return JOBS_BASE_URL;
        }

        String query = queryParams.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().isBlank())
                .map(entry -> entry.getKey() + "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8)
                        .replace("+", "%20"))
                .collect(Collectors.joining("&"));

        return query.isBlank() ? JOBS_BASE_URL : JOBS_BASE_URL + "?" + query;
    }

    private String normalizeLocationFilter(String location) {
        String lower = location.toLowerCase(Locale.ENGLISH)
                .replace("turkiye", "turkey");
        if (lower.contains("istanbul") && lower.contains("turkey")) {
            return "Istanbul";
        }
        return location;
    }

    private String normalizeDepartmentFilter(String department) {
        if (department.toLowerCase(Locale.ENGLISH).contains("quality assurance")) {
            return "Quality Assurance";
        }
        return department;
    }
}