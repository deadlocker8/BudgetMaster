package de.deadlocker8.budgetmaster.database.model.converter;

import de.deadlocker8.budgetmaster.accounts.Account;
import de.deadlocker8.budgetmaster.database.model.Converter;
import de.deadlocker8.budgetmaster.database.model.v12.BackupAccount_v12;
import de.deadlocker8.budgetmaster.icon.Icon;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AccountConverter implements Converter<Account, BackupAccount_v12>
{
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private final List<Icon> availableIcons;

	public AccountConverter(List<Icon> availableIcons)
	{
		this.availableIcons = availableIcons;
	}

	public Account convertToInternalForm(BackupAccount_v12 backupAccount)
	{
		if(backupAccount == null)
		{
			return null;
		}

		final Account account = new Account();
		account.setID(backupAccount.getID());
		account.setName(backupAccount.getName());
		account.setDescription(backupAccount.getDescription());
		account.setDefault(false);
		account.setSelected(false);
		account.setAccountState(backupAccount.getAccountState());
		account.setType(backupAccount.getType());
		account.setIconReference(getItemById(availableIcons, backupAccount.getIconReferenceID()));

		account.setStartDate(parseDate(backupAccount.getStartDate()));
		account.setEndDate(parseDate(backupAccount.getEndDate()));
		account.setInterestRate(backupAccount.getInterestRate());

		return account;
	}

	@Override
	public BackupAccount_v12 convertToExternalForm(Account internalAccount)
	{
		if(internalAccount == null)
		{
			return null;
		}

		final BackupAccount_v12 account = new BackupAccount_v12();
		account.setID(internalAccount.getID());
		account.setName(internalAccount.getName());
		account.setDescription(internalAccount.getDescription());
		account.setAccountState(internalAccount.getAccountState());
		account.setType(internalAccount.getType());

		account.setStartDate(formatDate(internalAccount.getStartDate()));
		account.setEndDate(formatDate(internalAccount.getEndDate()));
		account.setInterestRate(internalAccount.getInterestRate());

		final Icon icon = internalAccount.getIconReference();
		if(icon != null)
		{
			account.setIconReferenceID(icon.getID());
		}
		return account;
	}

	private static LocalDate parseDate(String dateString)
	{
		if(dateString == null)
		{
			return null;
		}

		return LocalDate.parse(dateString, DATE_FORMATTER);
	}

	private static String formatDate(LocalDate date)
	{
		if(date == null)
		{
			return null;
		}

		return date.format(DATE_FORMATTER);
	}
}
