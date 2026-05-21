package kg.nbkr.axelor.currency.jobs;

import com.axelor.inject.Beans;
import kg.nbkr.axelor.currency.dto.ImportResult;
import kg.nbkr.axelor.currency.service.CurrencyRateImportService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@DisallowConcurrentExecution
public class CurrencyRateDailyJob implements Job {

  private static final Logger LOG = LoggerFactory.getLogger(CurrencyRateDailyJob.class);

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    try {
      final ImportResult result = Beans.get(CurrencyRateImportService.class).importDailyRates();
      LOG.info(
          "NBKR daily job completed: date={}, total={}, created={}, updated={}",
          result.getDate(),
          result.getTotal(),
          result.getCreated(),
          result.getUpdated());
    } catch (Exception e) {
      LOG.error("NBKR daily job failed.", e);
      throw new JobExecutionException(e);
    }
  }
}
