package de.deadlocker8.budgetmaster.database.model.v12;

import de.deadlocker8.budgetmaster.accounts.AccountState;
import de.deadlocker8.budgetmaster.accounts.AccountType;

import java.util.Objects;

public class BackupAccount_v12
{
	private Integer ID;
	private String name;
	private String description;
	private AccountState accountState;
	private AccountType type;
	private Integer iconReferenceID;
	private String startDate;
	private String endDate;
	private Double interestRate;

	public BackupAccount_v12()
	{
		// for GSON
	}

	public BackupAccount_v12(Integer ID, String name, String description, AccountState accountState, AccountType type, Integer iconReferenceID, String startDate, String endDate, Double interestRate)
	{
		this.ID = ID;
		this.name = name;
		this.description = description;
		this.accountState = accountState;
		this.type = type;
		this.iconReferenceID = iconReferenceID;
		this.startDate = startDate;
		this.endDate = endDate;
		this.interestRate = interestRate;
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

	public String getStartDate()
	{
		return startDate;
	}

	public void setStartDate(String startDate)
	{
		this.startDate = startDate;
	}

	public String getEndDate()
	{
		return endDate;
	}

	public void setEndDate(String endDate)
	{
		this.endDate = endDate;
	}

	public Double getInterestRate()
	{
		return interestRate;
	}

	public void setInterestRate(Double interestRate)
	{
		this.interestRate = interestRate;
	}

	@Override
	public boolean equals(Object o)
	{
		if(this == o) return true;
		if(o == null || getClass() != o.getClass()) return false;
		BackupAccount_v12 that = (BackupAccount_v12) o;
		return Objects.equals(ID, that.ID) &&
				Objects.equals(name, that.name) &&
				Objects.equals(description, that.description) &&
				accountState == that.accountState &&
				type == that.type &&
				Objects.equals(iconReferenceID, that.iconReferenceID) &&
				Objects.equals(startDate, that.startDate) &&
				Objects.equals(endDate, that.endDate) &&
				Objects.equals(interestRate, that.interestRate);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(ID, name, description, accountState, type, iconReferenceID, startDate, endDate, interestRate);
	}

	@Override
	public String toString()
	{
		return "BackupAccount_v12{" +
				"ID=" + ID +
				", name='" + name + '\'' +
				", description='" + description + '\'' +
				", accountState=" + accountState +
				", type=" + type +
				", iconReferenceID=" + iconReferenceID +
				", startDate=" + startDate +
				", endDate=" + endDate +
				", interestRate=" + interestRate +
				'}';
	}
}
