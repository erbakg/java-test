package kg.nbkr.axelor.currency.service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import javax.inject.Inject;
import kg.nbkr.axelor.currency.dto.ImportResult;
import kg.nbkr.axelor.currency.dto.NbkrCurrencyRate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CurrencyRateImportServiceImpl implements CurrencyRateImportService {

  private static final ReentrantLock IMPORT_LOCK = new ReentrantLock();

  private final Logger log = LoggerFactory.getLogger(getClass());

  @Inject private NbkrCurrencyRateClient nbkrCurrencyRateClient;
  @Inject private CurrencyRatePersistenceService currencyRatePersistenceService;

  @Override
  public ImportResult importDailyRates() throws IOException, InterruptedException {
    IMPORT_LOCK.lockInterruptibly();
    try {
      final List<NbkrCurrencyRate> rates = nbkrCurrencyRateClient.fetchDailyRates();
      final ImportResult result = currencyRatePersistenceService.saveDailyRates(rates);

      log.info(
          "NBKR currency rates imported: date={}, total={}, created={}, updated={}",
          result.getDate(),
          result.getTotal(),
          result.getCreated(),
          result.getUpdated());
      return result;
    } finally {
      IMPORT_LOCK.unlock();
    }
  }
}
