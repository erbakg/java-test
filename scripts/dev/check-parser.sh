#!/usr/bin/env sh
set -eu

OUT_DIR="${TMPDIR:-/tmp}/nbkr-parser-test"
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

javac --release 11 -d "$OUT_DIR" \
  modules/axelor-currency-rate/src/main/java/kg/nbkr/axelor/currency/dto/NbkrCurrencyRate.java \
  modules/axelor-currency-rate/src/main/java/kg/nbkr/axelor/currency/service/CurrencyRateImportException.java \
  modules/axelor-currency-rate/src/main/java/kg/nbkr/axelor/currency/service/NbkrCurrencyRateParser.java \
  modules/axelor-currency-rate/src/test/java/kg/nbkr/axelor/currency/service/NbkrCurrencyRateParserSmokeTest.java

java -cp "$OUT_DIR" kg.nbkr.axelor.currency.service.NbkrCurrencyRateParserSmokeTest
