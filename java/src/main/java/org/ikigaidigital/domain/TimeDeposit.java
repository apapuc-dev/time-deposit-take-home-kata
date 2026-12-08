package org.ikigaidigital.domain;

import java.time.LocalDate;
import java.util.List;

public class TimeDeposit {
    private int id;
    private String planType;
    private Double balance;
    private LocalDate openedDate;
    private LocalDate lastInterestAppliedDate;
    private final List<Withdrawal> withdrawals;

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate) {
        this(id, planType, balance, openedDate, null);
    }

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate,
                       LocalDate lastInterestAppliedDate) {
        this(id, planType, balance, openedDate, lastInterestAppliedDate, List.of());
    }

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate,
                       LocalDate lastInterestAppliedDate, List<Withdrawal> withdrawals) {
        this.id = id;
        this.planType = planType;
        this.balance = balance;
        this.openedDate = openedDate;
        this.lastInterestAppliedDate = lastInterestAppliedDate;
        this.withdrawals = List.copyOf(withdrawals);
    }

    public int getId() { return id; }

    public String getPlanType() {
        return planType;
    }

    public Double getBalance() {
        return balance;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    /** Recorded withdrawals. The interest calculation does not use them. */
    public List<Withdrawal> getWithdrawals() {
        return withdrawals;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public void setLastInterestAppliedDate(LocalDate lastInterestAppliedDate) {
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }
}
