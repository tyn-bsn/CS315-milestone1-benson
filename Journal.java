
/**
 * Author: Tayan Benson
 * Description: Journal article citation class implementing the Citation ADT and Comparable.
 *              Formats output per IEEE style for periodicals/journals.
 * References: IEEE Editorial Style Manual / IEEE Reference Guide [1];
 *             Provided Citation.java interface and CitationHelper.java utilities.
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Journal implements Citation, Comparable<Citation> {

    // -----------------------------
    // Core citation attributes
    // -----------------------------
    private final String refId;
    private final String title;
    private final List<String> authors;
    private final int year;

    // -----------------------------
    // Journal-specific attributes
    // -----------------------------
    private final String periodicalAbbrev;
    private final Integer volume;
    private final Integer number;
    private final Integer startPage;
    private final Integer endPage;
    private final String monthAbbrev;
    private final String doi;

    // -----------------------------
    // Constructors
    // -----------------------------

    /**
     * Primary constructor for a journal citation.
     *
     * @param refId            unique reference id
     * @param title            article title
     * @param authors          list of author full names (e.g., "Grace Hopper")
     * @param year             publication year
     * @param periodicalAbbrev abbreviated periodical/journal title (IEEE style)
     * @param volume           optional volume (nullable)
     * @param number           optional issue number (nullable)
     * @param startPage        optional start page (nullable)
     * @param endPage          optional end page (nullable)
     * @param monthAbbrev      optional month abbreviation (e.g., "Sep.")
     * @param doi              optional DOI string (e.g., "10.1109/5.771073"); omit
     *                         "doi:" prefix here
     */
    public Journal(String refId, String title, List<String> authors, int year,
            String periodicalAbbrev, Integer volume, Integer number,
            Integer startPage, Integer endPage, String monthAbbrev, String doi) {

        this.refId = nonEmpty(refId, "refId");
        this.title = nonEmpty(title, "title");
        this.authors = deepCopyAuthors(authors);
        this.year = year;

        this.periodicalAbbrev = nonEmpty(periodicalAbbrev, "periodicalAbbrev");
        this.volume = volume;
        this.number = number;
        this.startPage = startPage;
        this.endPage = endPage;
        this.monthAbbrev = nullToEmpty(monthAbbrev);
        this.doi = nullToEmpty(doi);
    }

    /**
     * Convenience constructor for common fields without DOI and month.
     */
    public Journal(String refId, String title, List<String> authors, int year,
            String periodicalAbbrev, Integer volume, Integer number,
            Integer startPage, Integer endPage) {
        this(refId, title, authors, year, periodicalAbbrev, volume, number, startPage, endPage, "", "");
    }

    /**
     * Copy constructor (deep copy authors).
     */
    public Journal(Journal other) {
        this.refId = other.refId;
        this.title = other.title;
        this.authors = deepCopyAuthors(other.authors);
        this.year = other.year;
        this.periodicalAbbrev = other.periodicalAbbrev;
        this.volume = other.volume;
        this.number = other.number;
        this.startPage = other.startPage;
        this.endPage = other.endPage;
        this.monthAbbrev = other.monthAbbrev;
        this.doi = other.doi;
    }

    // -----------------------------
    // Private helpers
    // -----------------------------

    private static String nonEmpty(String s, String field) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must be non-empty");
        }
        return s.trim();
    }

    private static String nullToEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }

    private static List<String> deepCopyAuthors(List<String> authors) {
        if (authors == null || authors.isEmpty()) {
            throw new IllegalArgumentException("authors must be non-empty");
        }
        List<String> out = new ArrayList<>();
        for (String a : authors) {
            if (a == null || a.trim().isEmpty()) {
                throw new IllegalArgumentException("author names must be non-empty");
            }
            out.add(a.trim());
        }
        return out;
    }

    private String pagesString() {
        if (startPage != null && endPage != null) {
            if (Objects.equals(startPage, endPage)) {
                return "p. " + startPage;
            } else {
                return "pp. " + startPage + "-" + endPage;
            }
        } else if (startPage != null) {
            return "p. " + startPage;
        } else if (endPage != null) {
            return "p. " + endPage;
        }
        return "";
    }

    // -----------------------------
    // Citation interface
    // -----------------------------

    /**
     * Creates and returns a deep copy.
     */
    @Override
    public Citation clone() {
        return new Journal(this);
    }

    @Override
    public String getRefId() {
        return refId;
    }

    @Override
    public String getRefType() {
        return "Journal";
    }

    @Override
    public String getTitle() {
        return title;
    }

    /**
     * Returns an unmodifiable view to preserve encapsulation.
     */
    @Override
    public List<String> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    @Override
    public int getYear() {
        return year;
    }

    /**
     * Compare first by authors (lexicographically, case-insensitive, list-wise).
     * If authors equal, compare by title (case-insensitive), then year, then refId.
     */
    @Override
    public int compareTo(Citation other) {
        if (other == null)
            return 1;

        int authCmp = compareAuthors(this.authors, other.getAuthors());
        if (authCmp != 0)
            return authCmp;

        int titleCmp = this.title.compareToIgnoreCase(other.getTitle());
        if (titleCmp != 0)
            return titleCmp;

        int yearCmp = Integer.compare(this.year, other.getYear());
        if (yearCmp != 0)
            return yearCmp;

        return this.refId.compareToIgnoreCase(other.getRefId());
    }

    private static int compareAuthors(List<String> a, List<String> b) {
        int n = Math.min(a.size(), b.size());
        for (int i = 0; i < n; i++) {
            int c = a.get(i).compareToIgnoreCase(b.get(i));
            if (c != 0)
                return c;
        }
        return Integer.compare(a.size(), b.size());
    }

    /**
     * Builds the IEEE-style journal citation string.
     *
     * Format:
     * J. K. Author, "Name of Paper," Abbrev. Title of Periodical, vol. x, no. x,
     * pp. xxx-xxx, Abbrev. Month, year, doi: xxx.
     *
     * Optional fields (volume, number, pages, month, doi) are omitted if not
     * provided.
     */
    @Override
    public String getCitation() {
        StringBuilder sb = new StringBuilder();

        // Authors
        sb.append(CitationHelper.authorsToString(this.authors)).append(", ");

        // Title
        sb.append("\"").append(this.title).append("\", ");

        // Periodical abbrev
        sb.append(this.periodicalAbbrev);

        // Volume / number
        if (volume != null) {
            sb.append(", vol. ").append(volume);
        }
        if (number != null) {
            sb.append(", no. ").append(number);
        }

        // Pages
        String pgs = pagesString();
        if (!pgs.isEmpty()) {
            sb.append(", ").append(pgs);
        }

        // Month and year
        sb.append(", ");
        if (!monthAbbrev.isEmpty()) {
            sb.append(monthAbbrev).append(" ");
        }
        sb.append(year);

        // DOI
        if (!doi.isEmpty()) {
            sb.append(", doi: ").append(doi);
        }

        sb.append(".");

        return sb.toString();
    }

    /**
     * Returns the formatted citation string.
     */
    @Override
    public String toString() {
        return getCitation();
    }
}
