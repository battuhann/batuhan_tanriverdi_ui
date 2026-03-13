package com.insider.tests;

import com.insider.pages.*;
import com.insider.utils.Driver;
import org.testng.Assert;
import org.testng.annotations.Test;

public class InsiderJobsTest extends BaseTest {

    @Test
    public void testInsiderQAJobsEndToEnd() {
        // Step 1: Visit home page, verify it is opened and main blocks are loaded
        Driver.getDriver().get("https://insiderone.com/");
        HomePage homePage = new HomePage();
        homePage.acceptCookies();
        Assert.assertTrue(homePage.isHomePageOpened(), "Insider home page is not opened!");
        Assert.assertTrue(homePage.areMainBlocksLoaded(), "Home page main blocks are not loaded!");

        // Step 2: Go to Careers/QA page, click "See all QA jobs", filter and check jobs list
        Driver.getDriver().get("https://insiderone.com/careers/quality-assurance/");
        CareersPage careersPage = new CareersPage();
        Assert.assertTrue(careersPage.isCareersPageOpened(), "Careers page is not opened!");
        careersPage.clickSeeAllTeamsAndScrollUpToQA();
        careersPage.clickQualityAssuranceCard();

        JobsListPage jobsPage = new JobsListPage();
        jobsPage.filterByLocation("Istanbul, Turkiye");
        jobsPage.filterByDepartment("Quality Assurance");
        Assert.assertTrue(jobsPage.isJobsListPresent(), "Jobs list is not present after filtering!");

        // Step 3: Verify Position, Department, and Location contain expected values
        Assert.assertTrue(jobsPage.allDepartmentsContain("Quality Assurance"),
                "Not all department labels contain 'Quality Assurance'!");
        Assert.assertTrue(jobsPage.allPositionsContain("Quality Assurance"),
                "Not all job titles contain 'Quality Assurance'!");
        Assert.assertTrue(jobsPage.allLocationsContain("Istanbul, Turkiye"),
                "Not all job locations contain 'Istanbul, Turkiye'!");

        // Step 4: Click "View Role" and verify redirect to Lever application page
        jobsPage.clickViewRole(0);
        Assert.assertTrue(jobsPage.isOnLeverApplicationPage(), "Did not redirect to Lever Application form page!");
    }
}