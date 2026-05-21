package kg.nbkr.axelor.currency.service;

import com.google.inject.persist.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import javax.inject.Inject;
import kg.nbkr.axelor.currency.db.CurrencyRate;
import kg.nbkr.axelor.currency.db.repo.CurrencyRateRepository;
import kg.nbkr.axelor.currency.dto.ImportResult;
import kg.nbkr.axelor.currency.dto.NbkrCurrencyRate;

public class CurrencyRatePersistenceServiceImpl implements CurrencyRatePersistenceService {

  @Inject private CurrencyRateRepository currencyRateRepository;

  @Override
  @Transactional(rollbackOn = {Exception.class})
  public ImportResult saveDailyRates(List<NbkrCurrencyRate> rates) {
    Objects.requireNonNull(rates, "rates must not be null");
    if (rates.isEmpty()) {
      throw new CurrencyRateImportException("NBKR response does not contain currency rates.");
    }

    int created = 0;
    int updated = 0;
    final LocalDate importDate = rates.get(0).getDate();

    for (NbkrCurrencyRate source : rates) {
      if (!importDate.equals(source.getDate())) {
        throw new CurrencyRateImportException("NBKR response contains mixed rate dates.");
      }

      CurrencyRate target =
          currencyRateRepository
              .all()
              .filter("self.date = :date AND self.code = :code")
              .bind("date", source.getDate())
              .bind("code", source.getCode())
              .fetchOne();

      if (target == null) {
        target = new CurrencyRate();
        target.setCode(source.getCode());
        target.setDate(source.getDate());
        created++;
      } else {
        updated++;
      }

      target.setName(source.getName());
      target.setNominal(source.getNominal());
      target.setRate(source.getRate());

      currencyRateRepository.save(target);
    }

    return new ImportResult(importDate, rates.size(), created, updated);
  }
}
