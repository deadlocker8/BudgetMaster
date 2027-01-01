package de.deadlocker8.budgetmaster.accounts;

import com.google.gson.Gson;
import de.deadlocker8.budgetmaster.controller.BaseController;
import de.deadlocker8.budgetmaster.icon.IconService;
import de.deadlocker8.budgetmaster.services.CurrencyService;
import de.deadlocker8.budgetmaster.services.DateService;
import de.deadlocker8.budgetmaster.services.HelpersService;
import de.deadlocker8.budgetmaster.settings.SettingsService;
import de.deadlocker8.budgetmaster.utils.DateHelper;
import de.deadlocker8.budgetmaster.utils.FontAwesomeIcons;
import de.deadlocker8.budgetmaster.utils.Mappings;
import de.deadlocker8.budgetmaster.utils.ResourceNotFoundException;
import de.deadlocker8.budgetmaster.utils.WebRequestUtils;
import de.deadlocker8.budgetmaster.utils.notification.Notification;
import de.deadlocker8.budgetmaster.utils.notification.NotificationLinkBuilder;
import de.deadlocker8.budgetmaster.utils.notification.NotificationType;
import de.thecodelabs.utils.util.Localization;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;


@Controller
@RequestMapping(Mappings.ACCOUNTS)
public class AccountController extends BaseController
{
	private static class ModelAttributes
	{
		public static final String ALL_ENTITIES = "accounts";
		public static final String ONE_ENTITY = "account";
		public static final String ENTITY_TO_DELETE = "accountToDelete";
		public static final String CURRENT_ACCOUNT = "currentAccount";
		public static final String ACCOUNT_NOT_DELETABLE = "accountNotDeletable";
		public static final String AVAILABLE_ACCOUNT_STATES = "availableAccountStates";
		public static final String FONTAWESOME_ICONS = "fontawesomeIcons";
		public static final String ERROR = "error";
		public static final String NOTIFICATIONS = "notifications";
		public static final String TODAY = "today";
		public static final String FILTER_CONFIGURATION = "accountsFilterConfiguration";
		public static final String TIMELINE_ROWS = "timelineRows";
		public static final String TIMELINE_CHART_DATA = "timelineChartData";
		public static final String TIMELINE_NUMBER_OF_ACTIVE = "timelineNumberOfActive";
		public static final String TIMELINE_TOTAL_ACTIVE_AMOUNT = "timelineTotalActiveAmount";
	}

	private static class ReturnValues
	{
		public static final String SHOW_ALL = "accounts/accounts";
		public static final String REDIRECT_SHOW_ALL = "redirect:/accounts";
		public static final String NEW_ENTITY = "accounts/newAccount";
		public static final String DELETE_ENTITY = "accounts/deleteAccountModal";
		public static final String SETTINGS = "redirect:/settings";
		public static final String GLOBAL_ACCOUNT_SELECT_MODAL = "globalAccountSelectModal";
		public static final String TIMELINE = "accounts/timeline";
	}

	private static final String ACCOUNT_SELECTED_INDICATOR = "accountSelected=1";

	private final AccountService accountService;
	private final IconService iconService;
	private final SettingsService settingsService;
	private final AccountTimelineService accountTimelineService;
	private final CurrencyService currencyService;
	private final DateService dateService;
	private final HelpersService helpersService;

	@Autowired
	public AccountController(AccountService accountService, IconService iconService, SettingsService settingsService, AccountTimelineService accountTimelineService, CurrencyService currencyService, DateService dateService, HelpersService helpersService)
	{
		this.accountService = accountService;
		this.iconService = iconService;
		this.settingsService = settingsService;
		this.accountTimelineService = accountTimelineService;
		this.currencyService = currencyService;
		this.dateService = dateService;
		this.helpersService = helpersService;
	}

	@GetMapping("/timeline")
	public String timeline(Model model)
	{
		final LocalDate today = DateHelper.getCurrentDate();
		final List<AccountTimelineEntry> entries = accountTimelineService.getEntries(today);
		final List<AccountTimelineRow> rows = entries.stream()
				.map(this::createTimelineRow)
				.toList();

		final List<AccountTimelineEntry> activeEntries = entries.stream()
				.filter(entry -> entry.status().isActive())
				.toList();
		final int totalActiveAmount = activeEntries.stream()
				.map(AccountTimelineEntry::initialAmount)
				.filter(Objects::nonNull)
				.mapToInt(Integer::intValue)
				.sum();

		model.addAttribute(ModelAttributes.TIMELINE_ROWS, rows);
		model.addAttribute(ModelAttributes.TIMELINE_NUMBER_OF_ACTIVE, activeEntries.size());
		model.addAttribute(ModelAttributes.TIMELINE_TOTAL_ACTIVE_AMOUNT, currencyService.getCurrencyString(totalActiveAmount));
		model.addAttribute(ModelAttributes.TIMELINE_CHART_DATA, createTimelineChartData(rows));
		model.addAttribute(ModelAttributes.TODAY, today);
		return ReturnValues.TIMELINE;
	}

	private AccountTimelineRow createTimelineRow(AccountTimelineEntry entry)
	{
		final Account account = entry.account();

		final String amount = entry.initialAmount() == null ? "" : currencyService.getCurrencyString(entry.initialAmount().intValue());
		final String interestRate = account.getInterestRate() == null ? "" : helpersService.getInterestRateString(account.getInterestRate()) + " %";
		final String expectedInterest = entry.expectedInterest() == null ? "" : currencyService.getCurrencyString(entry.expectedInterest() / 100.0);

		return new AccountTimelineRow(account.getName(),
				amount,
				interestRate,
				dateService.getDateStringNormal(account.getStartDate()),
				dateService.getDateStringNormal(account.getEndDate()),
				account.getStartDate().toString(),
				account.getEndDate().toString(),
				entry.status(),
				expectedInterest);
	}

	private String createTimelineChartData(List<AccountTimelineRow> rows)
	{
		final List<Map<String, String>> chartData = new ArrayList<>();
		for(AccountTimelineRow row : rows)
		{
			final List<String> labelParts = new ArrayList<>();
			labelParts.add(row.name());
			labelParts.add(MessageFormat.format("{0} - {1}", row.startDate(), row.endDate()));
			if(!row.amount().isEmpty())
			{
				labelParts.add(row.amount());
			}
			if(!row.interestRate().isEmpty())
			{
				labelParts.add(row.interestRate());
			}

			final Map<String, String> item = new HashMap<>();
			item.put("name", row.name());
			item.put("start", row.startDateIso());
			item.put("end", row.endDateIso());
			item.put("label", String.join(" | ", labelParts));
			item.put("hoverText", String.join("<br>", labelParts) + "<br>" + Localization.getString(row.status().getLocalizationKey()));
			item.put("colorVariable", row.status().getColorVariable());
			item.put("fontColor", row.status().getFontColor());
			chartData.add(item);
		}

		return new Gson().toJson(chartData);
	}

	@GetMapping(value = "/{ID}/select")
	public String selectAccount(HttpServletRequest request, @PathVariable("ID") Integer ID)
	{
		accountService.selectAccount(ID);

		String referer = request.getHeader("Referer");
		if(referer.contains("database/import"))
		{
			return ReturnValues.SETTINGS;
		}

		if(referer.contains("highlight"))
		{
			final StringBuffer requestURL = request.getRequestURL();
			final String baseUrl = requestURL.substring(0, requestURL.length() - request.getRequestURI().length());
			referer = baseUrl + "/transactions";
		}

		if(referer.contains(ACCOUNT_SELECTED_INDICATOR))
		{
			return MessageFormat.format("redirect:{0}", referer);
		}
		else if(referer.contains("?"))
		{
			return MessageFormat.format("redirect:{0}&{1}", referer, ACCOUNT_SELECTED_INDICATOR);
		}
		else
		{
			return MessageFormat.format("redirect:{0}?{1}", referer, ACCOUNT_SELECTED_INDICATOR);
		}
	}

	@GetMapping(value = "/{ID}/setAsDefault")
	public String setAsDefault(HttpServletRequest request, @PathVariable("ID") Integer ID)
	{
		accountService.setAsDefaultAccount(ID);

		String referer = request.getHeader("Referer");
		if(referer.contains("database/import"))
		{
			return ReturnValues.SETTINGS;
		}
		return "redirect:" + referer;
	}

	@GetMapping
	public String accounts(Model model, HttpServletRequest request)
	{
		final AccountsFilterConfiguration accountsFilterConfiguration = getAccountsFilterConfiguration(request);
		model.addAttribute(ModelAttributes.ALL_ENTITIES, accountService.getFilteredEntitiesAsc(accountsFilterConfiguration));
		return ReturnValues.SHOW_ALL;
	}

	@GetMapping("/{ID}/requestDelete")
	public String requestDeleteAccount(Model model, @PathVariable("ID") Integer ID, HttpServletRequest request)
	{
		final AccountsFilterConfiguration accountsFilterConfiguration = getAccountsFilterConfiguration(request);
		model.addAttribute(ModelAttributes.ALL_ENTITIES, accountService.getFilteredEntitiesAsc(accountsFilterConfiguration));
		model.addAttribute(ModelAttributes.ENTITY_TO_DELETE, accountService.getRepository().getReferenceById(ID));
		return ReturnValues.DELETE_ENTITY;
	}

	@GetMapping("/{ID}/delete")
	public String deleteAccountAndReferringTransactions(HttpServletRequest servletRequest, WebRequest request, Model model, @PathVariable("ID") Integer ID)
	{
		// at least one account is required (to delete a sole account another one has to be created first)
		final Account accountToDelete = accountService.getRepository().getReferenceById(ID);
		if(accountService.getRepository().findAllByType(AccountType.CUSTOM).size() > 1)
		{
			accountService.deleteAccount(ID);
			WebRequestUtils.putNotification(request, new Notification(Localization.getString("notification.account.delete.success", accountToDelete.getName()), NotificationType.SUCCESS));
			return ReturnValues.REDIRECT_SHOW_ALL;
		}

		final AccountsFilterConfiguration accountsFilterConfiguration = getAccountsFilterConfiguration(servletRequest);
		model.addAttribute(ModelAttributes.ALL_ENTITIES, accountService.getFilteredEntitiesAsc(accountsFilterConfiguration));
		model.addAttribute(ModelAttributes.CURRENT_ACCOUNT, accountToDelete);
		model.addAttribute(ModelAttributes.ACCOUNT_NOT_DELETABLE, true);
		return ReturnValues.SHOW_ALL;
	}

	@GetMapping("/newAccount")
	public String newAccount(Model model)
	{
		Account emptyAccount = new Account();
		model.addAttribute(ModelAttributes.ONE_ENTITY, emptyAccount);
		model.addAttribute(ModelAttributes.AVAILABLE_ACCOUNT_STATES, AccountState.values());
		model.addAttribute(ModelAttributes.FONTAWESOME_ICONS, FontAwesomeIcons.ICONS);
		model.addAttribute(ModelAttributes.TODAY, LocalDate.now());
		return ReturnValues.NEW_ENTITY;
	}

	@GetMapping("/{ID}/edit")
	public String editAccount(Model model, @PathVariable("ID") Integer ID)
	{
		Optional<Account> accountOptional = accountService.getRepository().findById(ID);
		if(accountOptional.isEmpty())
		{
			throw new ResourceNotFoundException();
		}

		model.addAttribute(ModelAttributes.ONE_ENTITY, accountOptional.get());
		model.addAttribute(ModelAttributes.AVAILABLE_ACCOUNT_STATES, AccountState.values());
		model.addAttribute(ModelAttributes.FONTAWESOME_ICONS, FontAwesomeIcons.ICONS);
		model.addAttribute(ModelAttributes.TODAY, LocalDate.now());
		return ReturnValues.NEW_ENTITY;
	}

	@PostMapping(value = "/newAccount")
	public String post(HttpServletRequest request, WebRequest webRequest, Model model,
					   @ModelAttribute("NewAccount") Account account,
					   @RequestParam(value = "iconImageID", required = false) Integer iconImageID,
					   @RequestParam(value = "builtinIconIdentifier", required = false) String builtinIconIdentifier,
					   @RequestParam(value = "fontColor", required = false) String fontColor,
					   BindingResult bindingResult)
	{
		AccountValidator accountValidator = new AccountValidator();
		accountValidator.validate(account, bindingResult);

		boolean isNewAccount = account.getID() == null;
		boolean isNameAlreadyUsed = accountService.getRepository().findByName(account.getName()) != null;
		if(isNewAccount && isNameAlreadyUsed)
		{
			bindingResult.addError(new FieldError("NewAccount", "name", "", false, new String[]{"warning.duplicate.account.name"}, null, null));
		}

		boolean isAccountStateAllowed = isAccountStateAllowed(account);
		if(!isNewAccount && !isAccountStateAllowed)
		{
			final String warningMessage = Localization.getString("warning.account.edit.state", Localization.getString(AccountState.FULL_ACCESS.getLocalizationKey()));
			final Notification notification = new Notification(warningMessage, NotificationType.WARNING);

			// Adding an error to the bindingResult will result in an FTL template render instead of a redirect.
			// For redirects normally WebRequestUtils.putNotification() is used.
			// Using WebRequestUtils.putNotification() will not work in this case because NotificationAdvice is
			// executed BEFORE this controller method and therefore the notifications list is empty in the
			// resulting page.
			// Quickfix: explicitly set the model attribute "notifications"
			final List<Notification> notifications = WebRequestUtils.getNotifications(webRequest);
			notifications.add(notification);
			model.addAttribute(ModelAttributes.NOTIFICATIONS, notifications);

			bindingResult.addError(new FieldError("NewAccount", "state", account.getAccountState(), false, new String[]{"warning.account.edit.state"}, null, null));
		}

		account.updateIcon(iconService, iconImageID, builtinIconIdentifier, fontColor, accountService);

		if(bindingResult.hasErrors())
		{
			model.addAttribute(ModelAttributes.ERROR, bindingResult);
			model.addAttribute(ModelAttributes.ONE_ENTITY, account);
			model.addAttribute(ModelAttributes.AVAILABLE_ACCOUNT_STATES, AccountState.values());
			model.addAttribute(ModelAttributes.FONTAWESOME_ICONS, FontAwesomeIcons.ICONS);
			model.addAttribute(ModelAttributes.TODAY, LocalDate.now());
			return ReturnValues.NEW_ENTITY;
		}

		if(isNewAccount)
		{
			account.setType(AccountType.CUSTOM);
			account = accountService.getRepository().save(account);
		}
		else
		{
			accountService.updateExistingAccount(account);
		}

		final String link = NotificationLinkBuilder.buildEditLink(request, account.getName(), Mappings.ACCOUNTS, account.getID());
		WebRequestUtils.putNotification(webRequest, new Notification(Localization.getString("notification.account.save.success", link), NotificationType.SUCCESS));
		return ReturnValues.REDIRECT_SHOW_ALL;
	}

	private boolean isAccountStateAllowed(Account account)
	{
		List<Account> activatedAccounts = accountService.getRepository().findAllByTypeAndAccountStateOrderByNameAsc(AccountType.CUSTOM, AccountState.FULL_ACCESS);
		if(activatedAccounts.size() > 1)
		{
			return true;
		}

		final Account lastActivatedAccount = activatedAccounts.get(0);
		final boolean currentAccountIsLastActivated = lastActivatedAccount.getID().equals(account.getID());
		if(currentAccountIsLastActivated)
		{
			return account.getAccountState() == AccountState.FULL_ACCESS;
		}
		else
		{
			return true;
		}
	}

	@GetMapping("/globalAccountSelectModal")
	public String globalAccountSelectModal(Model model)
	{
		model.addAttribute(ModelAttributes.ALL_ENTITIES, accountService.getAllReadableAccounts());

		return ReturnValues.GLOBAL_ACCOUNT_SELECT_MODAL;
	}

	@GetMapping("/cancelReminder")
	public String cancelReminder(HttpServletRequest request)
	{
		settingsService.updateLastAccountEndDateReminderDate();
		return "redirect:" + request.getHeader("Referer");
	}

	@PostMapping(value = "/applyFilter")
	public String applyFilter(WebRequest request,
							  @ModelAttribute("AccountsFilter") AccountsFilterConfiguration accountsFilterConfiguration)
	{
		request.setAttribute(ModelAttributes.FILTER_CONFIGURATION, accountsFilterConfiguration, RequestAttributes.SCOPE_SESSION);
		return ReturnValues.REDIRECT_SHOW_ALL;
	}

	private AccountsFilterConfiguration getAccountsFilterConfiguration(HttpServletRequest request)
	{
		Object sessionAccountsFilterConfiguration = request.getSession().getAttribute(ModelAttributes.FILTER_CONFIGURATION);
		if(sessionAccountsFilterConfiguration == null)
		{
			request.getSession().setAttribute(ModelAttributes.FILTER_CONFIGURATION, AccountsFilterConfiguration.DEFAULT);
			return AccountsFilterConfiguration.DEFAULT;
		}
		return (AccountsFilterConfiguration) sessionAccountsFilterConfiguration;
	}
}