package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "timeDeposits")
public class TimeDepositEntity {

    @Id
    private Integer id;

    @Column(name = "planType", nullable = false)
    private String planType;

    @Column(name = "openedDate", nullable = false)
    private LocalDate openedDate;

    @Column(name = "lastInterestAppliedDate")
    private LocalDate lastInterestAppliedDate;

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @OneToMany(mappedBy = "timeDeposit")
    @OrderBy("date ASC, id ASC")
    @BatchSize(size = 100)
    private List<WithdrawalEntity> withdrawals = new ArrayList<>();

    protected TimeDepositEntity() {
        // for JPA
    }

    public Integer getId() {
        return id;
    }

    public String getPlanType() {
        return planType;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public List<WithdrawalEntity> getWithdrawals() {
        return withdrawals;
    }

    void updateBalance(BigDecimal balance, LocalDate lastInterestAppliedDate) {
        this.balance = balance;
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }
}
