import java.util.List;

public class CitationHelper {

    public static String formatAuthor(String authorName) {
        String[] nameParts = authorName.split(" ");
        if (nameParts.length < 2) {
            return authorName; // Return as is if there's no space
        } else {
            String author = "";
            for (int i = 0; i < nameParts.length - 1; i++) {
                if (!nameParts[i].isEmpty()) {
                    author += nameParts[i].charAt(0) + ". ";
                }
            }
            author += nameParts[nameParts.length - 1].trim();
            return author.trim();
        }

    }

    public static String authorsToString(List<String> authors) {
        StringBuilder authorsString = new StringBuilder();

        for (int i = 0; i < authors.size(); i++) {
            if (i > 0 && i == authors.size() - 1 && authors.size() > 1) {
                if (authors.size() > 2)
                    authorsString.append(", & ");
                else
                    authorsString.append(" & ");
            } else if (i > 0) {
                authorsString.append(", ");
            }

            authorsString.append(formatAuthor(authors.get(i)));
        }

        return authorsString.toString();
    }

}
