package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A withdrawal recorded against a time deposit. */
public record Withdrawal(int id, BigDecimal amount, LocalDate date) {
}
