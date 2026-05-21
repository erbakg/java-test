package kg.nbkr.axelor.currency.service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kg.nbkr.axelor.currency.dto.NbkrCurrencyRate;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class NbkrCurrencyRateParser {

  private static final DateTimeFormatter NBKR_DATE_FORMAT =
      DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

  private static final Map<String, String> DEFAULT_CURRENCY_NAMES = createDefaultCurrencyNames();

  public List<NbkrCurrencyRate> parse(InputStream inputStream) {
    try {
      final DocumentBuilderFactory factory = secureDocumentBuilderFactory();
      final DocumentBuilder builder = factory.newDocumentBuilder();
      final Document document = builder.parse(inputStream);
      document.getDocumentElement().normalize();

      final Element root = document.getDocumentElement();
      if (!"CurrencyRates".equals(root.getTagName())) {
        throw new CurrencyRateImportException(
            "Unexpected NBKR XML root element: " + root.getTagName());
      }

      final String dateText = root.getAttribute("Date");
      if (dateText == null || dateText.trim().isEmpty()) {
        throw new CurrencyRateImportException("NBKR XML does not contain the Date attribute.");
      }
      final LocalDate date = LocalDate.parse(dateText.trim(), NBKR_DATE_FORMAT);

      final NodeList currencyNodes = root.getElementsByTagName("Currency");
      final List<NbkrCurrencyRate> rates = new ArrayList<>(currencyNodes.getLength());

      for (int i = 0; i < currencyNodes.getLength(); i++) {
        final Element currency = (Element) currencyNodes.item(i);
        final String code = requiredAttribute(currency, "ISOCode").toUpperCase(Locale.ROOT);
        final int nominal = parsePositiveInteger(requiredText(currency, "Nominal"));
        final BigDecimal rate = parseDecimal(requiredText(currency, "Value"));
        final String name = readText(currency, "Name");

        rates.add(
            new NbkrCurrencyRate(
                code, resolveCurrencyName(code, name), nominal, rate, date));
      }

      return rates;
    } catch (CurrencyRateImportException e) {
      throw e;
    } catch (Exception e) {
      throw new CurrencyRateImportException("Failed to parse NBKR daily currency rates XML.", e);
    }
  }

  private static DocumentBuilderFactory secureDocumentBuilderFactory() throws Exception {
    final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
    factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
    factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
    factory.setXIncludeAware(false);
    factory.setExpandEntityReferences(false);
    return factory;
  }

  private static String requiredAttribute(Element element, String attributeName) {
    final String value = element.getAttribute(attributeName);
    if (value == null || value.trim().isEmpty()) {
      throw new CurrencyRateImportException(
          "NBKR Currency element does not contain required attribute: " + attributeName);
    }
    return value.trim();
  }

  private static String requiredText(Element element, String tagName) {
    final String value = readText(element, tagName);
    if (value == null || value.trim().isEmpty()) {
      throw new CurrencyRateImportException(
          "NBKR Currency element does not contain required tag: " + tagName);
    }
    return value.trim();
  }

  private static String readText(Element element, String tagName) {
    final NodeList nodes = element.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      final Node node = nodes.item(i);
      if (node instanceof Element && tagName.equals(node.getNodeName())) {
        return node.getTextContent();
      }
    }
    return null;
  }

  private static int parsePositiveInteger(String value) {
    final int result = Integer.parseInt(value.trim());
    if (result <= 0) {
      throw new CurrencyRateImportException("NBKR currency nominal must be positive.");
    }
    return result;
  }

  private static BigDecimal parseDecimal(String value) {
    return new BigDecimal(value.trim().replace("\u00A0", "").replace(" ", "").replace(',', '.'));
  }

  private static String resolveCurrencyName(String code, String nameFromXml) {
    if (nameFromXml != null && !nameFromXml.trim().isEmpty()) {
      return nameFromXml.trim();
    }
    return DEFAULT_CURRENCY_NAMES.getOrDefault(code, code);
  }

  private static Map<String, String> createDefaultCurrencyNames() {
    final Map<String, String> names = new HashMap<>();
    names.put("USD", "Доллар США");
    names.put("EUR", "ЕВРО");
    names.put("RUB", "Российский рубль");
    names.put("KZT", "Казахский тенге");
    names.put("CNY", "Китайский юань Жэньминьби");
    return Collections.unmodifiableMap(names);
  }
}
