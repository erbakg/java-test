package kg.nbkr.axelor.currency.web;

import com.axelor.rpc.ActionRequest;
import com.axelor.rpc.ActionResponse;
import com.google.inject.servlet.RequestScoped;
import java.io.IOException;
import javax.inject.Inject;
import kg.nbkr.axelor.currency.dto.ImportResult;
import kg.nbkr.axelor.currency.service.CurrencyRateImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestScoped
public class CurrencyRateController {

  private final Logger log = LoggerFactory.getLogger(getClass());

  @Inject private CurrencyRateImportService currencyRateImportService;

  public void sync(ActionRequest request, ActionResponse response) {
    try {
      final ImportResult result = currencyRateImportService.importDailyRates();
      response.setNotify(
          String.format(
              "NBKR rates updated. Date: %s, total: %d, created: %d, updated: %d.",
              result.getDate(), result.getTotal(), result.getCreated(), result.getUpdated()));
      response.setReload(true);
      response.setSignal("refresh-tab", null);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Manual NBKR currency rates import was interrupted.", e);
      response.setError("NBKR rates import was interrupted.");
    } catch (IOException e) {
      log.error("Manual NBKR currency rates import failed.", e);
      response.setError("Failed to load NBKR rates: " + e.getMessage());
    } catch (RuntimeException e) {
      log.error("Manual NBKR currency rates import failed.", e);
      response.setError("Failed to import NBKR rates: " + e.getMessage());
    }
  }
}
