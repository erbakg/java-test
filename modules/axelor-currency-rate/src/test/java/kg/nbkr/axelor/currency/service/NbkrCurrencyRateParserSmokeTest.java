package kg.nbkr.axelor.currency.service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import kg.nbkr.axelor.currency.dto.NbkrCurrencyRate;

public class NbkrCurrencyRateParserSmokeTest {

  public static void main(String[] args) {
    final String xml =
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<CurrencyRates Name=\"Daily Exchange Rates\" Date=\"21.12.2018\">"
            + "<Currency ISOCode=\"USD\"><Nominal>1</Nominal><Value>69,8381</Value></Currency>"
            + "<Currency ISOCode=\"EUR\"><Nominal>1</Nominal><Value>79,7970</Value></Currency>"
            + "</CurrencyRates>";

    final List<NbkrCurrencyRate> rates =
        new NbkrCurrencyRateParser()
            .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

    if (rates.size() != 2) {
      throw new AssertionError("Expected 2 rates, got " + rates.size());
    }
    if (!LocalDate.of(2018, 12, 21).equals(rates.get(0).getDate())) {
      throw new AssertionError("Unexpected rate date: " + rates.get(0).getDate());
    }
    if (!"USD".equals(rates.get(0).getCode())) {
      throw new AssertionError("Unexpected code: " + rates.get(0).getCode());
    }
    if (rates.get(0).getRate().scale() != 4) {
      throw new AssertionError("Unexpected scale: " + rates.get(0).getRate().scale());
    }
  }
}
