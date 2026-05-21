package kg.nbkr.axelor.currency.service;

import com.axelor.app.AppSettings;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import javax.inject.Inject;
import kg.nbkr.axelor.currency.dto.NbkrCurrencyRate;

public class NbkrCurrencyRateClient {

  private static final String DEFAULT_DAILY_RATES_URL = "https://www.nbkr.kg/XML/daily.xml";
  private static final String DAILY_RATES_URL_KEY = "nbkr.currency.daily-url";
  private static final String CONNECT_TIMEOUT_KEY = "nbkr.currency.connect-timeout-seconds";
  private static final String REQUEST_TIMEOUT_KEY = "nbkr.currency.request-timeout-seconds";

  private final URI dailyRatesUri;
  private final HttpClient httpClient;
  private final NbkrCurrencyRateParser parser;
  private final Duration requestTimeout;

  @Inject
  public NbkrCurrencyRateClient(NbkrCurrencyRateParser parser) {
    this(
        parser,
        createHttpClient(resolveTimeout(CONNECT_TIMEOUT_KEY, 15)),
        URI.create(AppSettings.get().get(DAILY_RATES_URL_KEY, DEFAULT_DAILY_RATES_URL)),
        resolveTimeout(REQUEST_TIMEOUT_KEY, 30));
  }

  NbkrCurrencyRateClient(
      NbkrCurrencyRateParser parser,
      HttpClient httpClient,
      URI dailyRatesUri,
      Duration requestTimeout) {
    this.parser = Objects.requireNonNull(parser, "parser must not be null");
    this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
    this.dailyRatesUri = Objects.requireNonNull(dailyRatesUri, "dailyRatesUri must not be null");
    this.requestTimeout = requirePositive(requestTimeout, "requestTimeout");
  }

  public List<NbkrCurrencyRate> fetchDailyRates() throws IOException, InterruptedException {
    final HttpRequest request =
        HttpRequest.newBuilder(dailyRatesUri)
            .timeout(requestTimeout)
            .header("Accept", "application/xml,text/xml")
            .GET()
            .build();

    final HttpResponse<InputStream> response =
        httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

    if (response.statusCode() < 200 || response.statusCode() >= 300) {
      throw new IOException(
          "NBKR daily rates request failed with HTTP status " + response.statusCode());
    }

    try (InputStream body = response.body()) {
      return parser.parse(body);
    }
  }

  private static HttpClient createHttpClient(Duration connectTimeout) {
    return HttpClient.newBuilder()
        .connectTimeout(requirePositive(connectTimeout, "connectTimeout"))
        .build();
  }

  private static Duration resolveTimeout(String key, int defaultSeconds) {
    final int seconds = AppSettings.get().getInt(key, defaultSeconds);
    if (seconds <= 0) {
      throw new CurrencyRateImportException(key + " must be positive.");
    }
    return Duration.ofSeconds(seconds);
  }

  private static Duration requirePositive(Duration duration, String fieldName) {
    final Duration safeDuration = Objects.requireNonNull(duration, fieldName + " must not be null");
    if (safeDuration.isZero() || safeDuration.isNegative()) {
      throw new IllegalArgumentException(fieldName + " must be positive");
    }
    return safeDuration;
  }
}
