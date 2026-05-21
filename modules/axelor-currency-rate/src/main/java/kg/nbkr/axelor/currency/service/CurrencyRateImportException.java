package kg.nbkr.axelor.currency.service;

public class CurrencyRateImportException extends RuntimeException {

  public CurrencyRateImportException(String message) {
    super(message);
  }

  public CurrencyRateImportException(String message, Throwable cause) {
    super(message, cause);
  }
}
