package kg.nbkr.axelor.currency.dto;

import java.time.LocalDate;
import java.util.Objects;

public class ImportResult {

  private final LocalDate date;
  private final int total;
  private final int created;
  private final int updated;

  public ImportResult(LocalDate date, int total, int created, int updated) {
    if (total < 0 || created < 0 || updated < 0) {
      throw new IllegalArgumentException("Import counters must not be negative.");
    }
    if (created + updated != total) {
      throw new IllegalArgumentException("Created and updated counters must match total.");
    }
    this.date = Objects.requireNonNull(date, "date must not be null");
    this.total = total;
    this.created = created;
    this.updated = updated;
  }

  public LocalDate getDate() {
    return date;
  }

  public int getTotal() {
    return total;
  }

  public int getCreated() {
    return created;
  }

  public int getUpdated() {
    return updated;
  }
}
