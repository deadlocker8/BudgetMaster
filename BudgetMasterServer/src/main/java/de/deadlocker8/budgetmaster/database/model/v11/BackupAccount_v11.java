package de.deadlocker8.budgetmaster.database.model.v11;

import de.deadlocker8.budgetmaster.accounts.AccountState;
import de.deadlocker8.budgetmaster.accounts.AccountType;
import de.deadlocker8.budgetmaster.database.model.BackupInfo;
import de.deadlocker8.budgetmaster.database.model.Upgradeable;
import de.deadlocker8.budgetmaster.database.model.v12.BackupAccount_v12;

import java.util.List;
import java.util.Objects;

public class BackupAccount_v11 implements Upgradeable<BackupAccount_v12>
{
	private Integer ID;
	private String name;
	private String description;
	private AccountState accountState;
	private AccountType type;
	private Integer iconReferenceID;
	private String endDate;

	public BackupAccount_v11()
	{
		// for GSON
	}

	public BackupAccount_v11(Integer ID, String name, String description, AccountState accountState, AccountType type, Integer iconReferenceID, String endDate)
	{
		this.ID = ID;
		this.name = name;
		this.description = description;
		this.accountState = accountState;
		this.type = type;
		this.iconReferenceID = iconReferenceID;
		this.endDate = endDate;
	}

	public Integer getID()
	{
		return ID;
	}

	public void setID(Integer ID)
	{
		this.ID = ID;
	}

	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public AccountState getAccountState()
	{
		return accountState;
	}

	public void setAccountState(AccountState accountState)
	{
		this.accountState = accountState;
	}

	public AccountType getType()
	{
		return type;
	}

	public void setType(AccountType type)
	{
		this.type = type;
	}

	public Integer getIconReferenceID()
	{
		return iconReferenceID;
	}

	public void setIconReferenceID(Integer iconReferenceID)
	{
		this.iconReferenceID = iconReferenceID;
	}

	public String getEndDate()
	{
		return endDate;
	}

	public void setEndDate(String endDate)
	{
		this.endDate = endDate;
	}

	@Override
	public boolean equals(Object o)
	{
		if(this == o) return true;
		if(o == null || getClass() != o.getClass()) return false;
		BackupAccount_v11 that = (BackupAccount_v11) o;
		return Objects.equals(ID, that.ID) &&
				Objects.equals(name, that.name) &&
				Objects.equals(description, that.description) &&
				accountState == that.accountState &&
				type == that.type &&
				Objects.equals(iconReferenceID, that.iconReferenceID) &&
				Objects.equals(endDate, that.endDate);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(ID, name, description, accountState, type, iconReferenceID, endDate);
	}

	@Override
	public String toString()
	{
		return "BackupAccount_v7{" +
				"ID=" + ID +
				", name='" + name + '\'' +
				", description='" + description + '\'' +
				", accountState=" + accountState +
				", type=" + type +
				", iconReferenceID=" + iconReferenceID +
				", endDate=" + endDate +
				'}';
	}

	@Override
	public BackupAccount_v12 upgrade(List<BackupInfo> backupInfoItems)
	{
		return new BackupAccount_v12(ID, name, description, accountState, type, iconReferenceID, null, endDate, null);
	}
}
