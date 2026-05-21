package kg.nbkr.axelor.currency.service;

import java.io.IOException;
import kg.nbkr.axelor.currency.dto.ImportResult;

public interface CurrencyRateImportService {

  ImportResult importDailyRates() throws IOException, InterruptedException;
}
