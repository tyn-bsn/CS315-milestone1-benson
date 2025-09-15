import java.util.List;

public interface Citation {

    /**
     * Creates and returns a deep copy of this citation.
     * 
     * @return a new Citation object that is a deep copy of this one
     */
    Citation clone();

    //////////////////////////////////////////////////////////////
    // Getters

    /**
     * Returns the reference ID of the citation.
     * 
     * @return refID as a String
     */
    String getRefId();

    /**
     * Returns the reference type of the citation.
     * 
     * @return refType as a String
     */
    String getRefType();

    /**
     * Returns the title of the citation.
     * 
     * @return title as a String
     */
    String getTitle();

    /**
     * Returns a list of authors, which are strings.
     * 
     * @return authors as a List of Strings
     */
    List<String> getAuthors();

    /**
     * Returns the publication year of the citation.
     * 
     * @return year as an int
     */
    int getYear();

    /**
     * Compares this citation with another citation for ordering.
     * 
     * @param other - the other citation to compare against this
     * @return an integer: negative if this < other, zero if this == other, positive
     *         if this > other
     */
    int compareTo(Citation other);

    //////////////////////////////////////////////////////////////
    // Build reference and toString methods

    /**
     * Generates and returns the citation in a formatted string.
     * 
     * @return formatted citation string
     */
    public String getCitation();

    /**
     * Overrides the default toString method to return the citation string.
     * 
     * @return citation string
     */
    public String toString();

}
