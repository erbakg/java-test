package kg.nbkr.axelor.currency.service;

import java.util.List;
import kg.nbkr.axelor.currency.dto.ImportResult;
import kg.nbkr.axelor.currency.dto.NbkrCurrencyRate;

public interface CurrencyRatePersistenceService {

  ImportResult saveDailyRates(List<NbkrCurrencyRate> rates);
}
