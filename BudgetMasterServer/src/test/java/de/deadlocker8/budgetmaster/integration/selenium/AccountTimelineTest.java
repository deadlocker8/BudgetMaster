package de.deadlocker8.budgetmaster.integration.selenium;

import de.deadlocker8.budgetmaster.accounts.Account;
import de.deadlocker8.budgetmaster.accounts.AccountTimelineStatus;
import de.deadlocker8.budgetmaster.authentication.UserService;
import de.deadlocker8.budgetmaster.integration.helpers.IntegrationTestHelper;
import de.deadlocker8.budgetmaster.integration.helpers.SeleniumTestBase;
import de.thecodelabs.utils.util.Localization;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTimelineTest extends SeleniumTestBase
{
	private static IntegrationTestHelper helper;

	@Override
	protected void importDatabaseOnce()
	{
		helper = new IntegrationTestHelper(driver, port);
		helper.start();
		helper.login(UserService.DEFAULT_PASSWORD);
		helper.hideBackupReminder();
		helper.hideWhatsNewDialog();

		String path = Account.class.getClassLoader().getResource("AccountTimelineDatabase.json").getFile().replace("/", File.separator);
		helper.uploadDatabase(path);
	}

	@Test
	void test_openTimelineFromAccountsOverview()
	{
		driver.get(helper.getUrl() + "/accounts");
		driver.findElement(By.id("button-account-timeline")).click();

		final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("account-timeline-table")));

		assertThat(IntegrationTestHelper.getTextNode(driver.findElement(By.className("headline"))))
				.isEqualTo(Localization.getString("account.timeline.title"));

		wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#account-timeline-chart .main-svg")));
		assertThat(driver.findElements(By.cssSelector("#account-timeline-chart .bars .point"))).hasSize(3);

		final List<WebElement> summaryCards = driver.findElements(By.className("account-timeline-summary-card"));
		assertThat(summaryCards).hasSize(2);
		assertThat(summaryCards.get(0).getText()).isEqualTo(Localization.getString("account.timeline.summary.numberOfActive") + ": 1");
		assertThat(summaryCards.get(1).getText()).isEqualTo(Localization.getString("account.timeline.summary.totalActiveAmount") + ": 10,000.00 €");

		final List<WebElement> rows = driver.findElements(By.className("account-timeline-row"));
		assertThat(rows).hasSize(3);
		assertRow(rows.get(0), "Ended deposit", "5,000.00 €", "1.5 %", "01.01.20", "01.01.21", AccountTimelineStatus.ENDED, "75.00 €");
		assertRow(rows.get(1), "Running deposit", "10,000.00 €", "2.5 %", "01.01.20", "31.12.99", AccountTimelineStatus.RUNNING, null);
		assertRow(rows.get(2), "Planned deposit", "-", "-", "01.01.98", "01.01.99", AccountTimelineStatus.PLANNED, "-");
	}

	private void assertRow(WebElement row, String name, String amount, String interestRate, String startDate, String endDate, AccountTimelineStatus status, String expectedInterest)
	{
		final List<WebElement> columns = row.findElements(By.tagName("td"));
		assertThat(columns).hasSize(7);
		assertThat(columns.get(0).getText()).isEqualTo(name);
		assertThat(columns.get(1).getText()).isEqualTo(amount);
		assertThat(columns.get(2).getText()).isEqualTo(interestRate);
		assertThat(columns.get(3).getText()).isEqualTo(startDate);
		assertThat(columns.get(4).getText()).isEqualTo(endDate);
		assertThat(columns.get(5).getText()).isEqualTo(Localization.getString(status.getLocalizationKey()));
		if(expectedInterest == null)
		{
			assertThat(columns.get(6).getText()).isNotEqualTo("-");
		}
		else
		{
			assertThat(columns.get(6).getText()).isEqualTo(expectedInterest);
		}
	}
}
