import java.util.List;

/**
 * Summary record for reporting totals.
 */
public record LibrarySummary(int totalBooks, int borrowedCount, int availableCount, List<String> borrowedTitles) {}