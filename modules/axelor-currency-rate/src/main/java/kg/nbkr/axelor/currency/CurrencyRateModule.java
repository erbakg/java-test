package kg.nbkr.axelor.currency;

import com.axelor.app.AxelorModule;
import kg.nbkr.axelor.currency.service.CurrencyRateImportService;
import kg.nbkr.axelor.currency.service.CurrencyRateImportServiceImpl;
import kg.nbkr.axelor.currency.service.CurrencyRatePersistenceService;
import kg.nbkr.axelor.currency.service.CurrencyRatePersistenceServiceImpl;
import kg.nbkr.axelor.currency.service.NbkrCurrencyRateClient;
import kg.nbkr.axelor.currency.service.NbkrCurrencyRateParser;

public class CurrencyRateModule extends AxelorModule {

  @Override
  protected void configure() {
    bind(CurrencyRateImportService.class).to(CurrencyRateImportServiceImpl.class).asEagerSingleton();
    bind(CurrencyRatePersistenceService.class).to(CurrencyRatePersistenceServiceImpl.class);
    bind(NbkrCurrencyRateClient.class).asEagerSingleton();
    bind(NbkrCurrencyRateParser.class).asEagerSingleton();
  }
}
