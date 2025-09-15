
/**
 * Author: Tayan Benson
 * Description: Conference paper citation class implementing the Citation ADT and Comparable.
 *              Formats output per IEEE style for conference proceedings.
 * References: IEEE Editorial Style Manual / IEEE Reference Guide [1];
 *             Provided Citation.java interface and CitationHelper.java utilities.
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Conference implements Citation, Comparable<Citation> {

    // -----------------------------
    // Core citation attributes
    // -----------------------------
    private final String refId;
    private final String title;
    private final List<String> authors;
    private final int year;

    // -----------------------------
    // Conference-specific attributes
    // -----------------------------
    private final String conferenceName;
    private final String location;
    private final String monthAndDays;
    private final Integer startPage;
    private final Integer endPage;

    // -----------------------------
    // Constructors
    // -----------------------------

    /**
     * Primary constructor for a conference citation.
     *
     * @param refId          unique reference id
     * @param title          paper title
     * @param authors        list of author full names (e.g., "Grace Hopper")
     * @param year           publication year
     * @param conferenceName abbreviated conference name (IEEE-style)
     * @param location       optional location; may be null/empty if omitted
     * @param monthAndDays   optional month/day string already abbreviated (e.g.,
     *                       "Aug.", "Aug. 25–30")
     * @param startPage      optional start page (nullable)
     * @param endPage        optional end page (nullable)
     */
    public Conference(String refId, String title, List<String> authors, int year,
            String conferenceName, String location, String monthAndDays,
            Integer startPage, Integer endPage) {

        // defensive copies + validation
        this.refId = nonEmpty(refId, "refId");
        this.title = nonEmpty(title, "title");
        this.authors = deepCopyAuthors(authors);
        this.year = year;
        this.conferenceName = nonEmpty(conferenceName, "conferenceName");
        this.location = nullToEmpty(location);
        this.monthAndDays = nullToEmpty(monthAndDays);
        this.startPage = startPage;
        this.endPage = endPage;
    }

    /**
     * Convenience constructor without pages.
     */
    public Conference(String refId, String title, List<String> authors, int year,
            String conferenceName, String location, String monthAndDays) {
        this(refId, title, authors, year, conferenceName, location, monthAndDays, null, null);
    }

    /**
     * Copy constructor (deep copy for authors list).
     */
    public Conference(Conference other) {
        this.refId = other.refId;
        this.title = other.title;
        this.authors = deepCopyAuthors(other.authors);
        this.year = other.year;
        this.conferenceName = other.conferenceName;
        this.location = other.location;
        this.monthAndDays = other.monthAndDays;
        this.startPage = other.startPage;
        this.endPage = other.endPage;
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
        return new Conference(this);
    }

    @Override
    public String getRefId() {
        return refId;
    }

    @Override
    public String getRefType() {
        return "Conference";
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
     * If authors are equal, compare by title (case-insensitive), then year, then
     * refId.
     *
     * @param other the other citation
     * @return negative/zero/positive per Comparable contract
     */
    @Override
    public int compareTo(Citation other) {
        if (other == null)
            return 1;

        // 1) Authors list comparison
        int authCmp = compareAuthors(this.authors, other.getAuthors());
        if (authCmp != 0)
            return authCmp;

        // 2) Title (case-insensitive)
        int titleCmp = this.title.compareToIgnoreCase(other.getTitle());
        if (titleCmp != 0)
            return titleCmp;

        // 3) Year
        int yearCmp = Integer.compare(this.year, other.getYear());
        if (yearCmp != 0)
            return yearCmp;

        // 4) refId
        return this.refId.compareToIgnoreCase(other.getRefId());
    }

    private static int compareAuthors(List<String> a, List<String> b) {
        int n = Math.min(a.size(), b.size());
        for (int i = 0; i < n; i++) {
            // Compare case-insensitive by raw author strings
            int c = a.get(i).compareToIgnoreCase(b.get(i));
            if (c != 0)
                return c;
        }
        // If all equal up to min size, shorter list comes first
        return Integer.compare(a.size(), b.size());
    }

    /**
     * Builds the IEEE-style conference citation string.
     *
     * Format:
     * J. K. Author, "Title of Paper," in Abbrev. Conf. Name, [Location], [Month
     * Day(s)] Year, p./pp. xxx-xxx.
     *
     * Optional fields (location, month/day, pages) are omitted if empty.
     *
     * @return formatted citation string
     */
    @Override
    public String getCitation() {
        StringBuilder sb = new StringBuilder();

        // Authors: use helper to convert "First Middle Last" -> "F. M. Last"
        sb.append(CitationHelper.authorsToString(this.authors)).append(", ");

        // Title in quotes, IEEE uses comma inside the quotes typical; we follow
        // provided pattern with comma after title
        sb.append("\"").append(this.title).append("\", ");

        // "in <conf>, "
        sb.append("in ").append(this.conferenceName);

        // Optional location
        if (!location.isEmpty()) {
            sb.append(", ").append(this.location);
        }

        // Date + year
        // include a comma before date/year portion if we added location or not
        sb.append(", ");
        if (!monthAndDays.isEmpty()) {
            sb.append(monthAndDays).append(" ");
        }
        sb.append(this.year);

        // Pages
        String pgs = pagesString();
        if (!pgs.isEmpty()) {
            sb.append(", ").append(pgs);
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