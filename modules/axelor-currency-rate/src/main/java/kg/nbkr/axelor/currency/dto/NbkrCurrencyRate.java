package kg.nbkr.axelor.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class NbkrCurrencyRate {

  private final String code;
  private final String name;
  private final int nominal;
  private final BigDecimal rate;
  private final LocalDate date;

  public NbkrCurrencyRate(
      String code, String name, int nominal, BigDecimal rate, LocalDate date) {
    if (nominal <= 0) {
      throw new IllegalArgumentException("nominal must be positive");
    }
    final BigDecimal safeRate = Objects.requireNonNull(rate, "rate must not be null");
    if (safeRate.signum() < 0) {
      throw new IllegalArgumentException("rate must not be negative");
    }

    this.code = requireText(code, "code");
    this.name = requireText(name, "name");
    this.nominal = nominal;
    this.rate = safeRate;
    this.date = Objects.requireNonNull(date, "date must not be null");
  }

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public int getNominal() {
    return nominal;
  }

  public BigDecimal getRate() {
    return rate;
  }

  public LocalDate getDate() {
    return date;
  }

  private static String requireText(String value, String fieldName) {
    final String safeValue = Objects.requireNonNull(value, fieldName + " must not be null").trim();
    if (safeValue.isEmpty()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
    return safeValue;
  }
}
