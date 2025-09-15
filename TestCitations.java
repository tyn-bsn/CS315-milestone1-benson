
/**
 * Author: Tayan Benson
 * Description: Simple driver program to test Conference and Journal classes that implement the
 *              Citation interface. Verifies constructors, formatting (getCitation/toString),
 *              compareTo ordering, and clone deep copy behavior.
 * References: Provided Citation.java and CitationHelper.java; IEEE reference formats per assignment.
 *             Used A.I. to help write Asserts and test cases as I've never done so in Java.
 */

import java.util.Arrays;

public class TestCitations {

    // Tiny assert helper for readable pass/fail lines
    private static void assertEquals(String label, Object expected, Object actual) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            System.out.println("[PASS] " + label);
        } else {
            System.out.println("[FAIL] " + label + "\n       expected: " + expected + "\n       actual:   " + actual);
        }
    }

    private static void assertTrue(String label, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + label);
        } else {
            System.out.println("[FAIL] " + label);
        }
    }

    public static void main(String[] args) {
        System.out.println("========== CS315 Citation Manager: Smoke Tests ==========\n");

        // ----------------------------------------------------
        // a.i Constructor works (no exceptions and fields set)
        // ----------------------------------------------------
        Conference conf1 = new Conference(
                "C1",
                "Hello World.",
                Arrays.asList("Ada Lovelace", "Alan Mathison Turing"),
                1994,
                "DEFCON",
                "Las Vegas, NV, USA",
                "Aug. 25",
                3, 15);

        Conference conf2 = new Conference(
                "C2",
                "Secure Kernels",
                Arrays.asList("Barbara Liskov"),
                2000,
                "Proc. IEEE S&P",
                "", // no location
                "May", // month only
                101, 120);

        Journal journal1 = new Journal(
                "J1",
                "On Computable Numbers, with an Application to the Entscheidungsproblem",
                Arrays.asList("Alan Mathison Turing"),
                1936,
                "Proc. Lond. Math. Soc.",
                42,
                2,
                230, 265,
                "Nov.",
                "10.1093/plms/s2-42.1.230");

        // If we got here without exceptions, constructors worked:
        System.out.println("[PASS] Constructors instantiated without exceptions\n");

        // ----------------------------------------------------
        // a.ii getCitation / toString formatting checks
        // ----------------------------------------------------
        String expectedConf1 = "A. Lovelace & A. M. Turing, \"Hello World.\", in DEFCON, Las Vegas, NV, USA, Aug. 25 1994, pp. 3-15.";
        String expectedConf2 = "B. Liskov, \"Secure Kernels\", in Proc. IEEE S&P, May 2000, pp. 101-120.";
        String expectedJournal1 = "A. M. Turing, \"On Computable Numbers, with an Application to the Entscheidungsproblem\", Proc. Lond. Math. Soc., vol. 42, no. 2, pp. 230-265, Nov. 1936, doi: 10.1093/plms/s2-42.1.230.";

        // getCitation()
        assertEquals("Conference.getCitation() conf1",
                expectedConf1, conf1.getCitation());
        assertEquals("Conference.getCitation() conf2",
                expectedConf2, conf2.getCitation());
        assertEquals("Journal.getCitation() journal1",
                expectedJournal1, journal1.getCitation());

        // toString() should match getCitation()
        assertEquals("Conference.toString() conf1 == getCitation()", conf1.getCitation(), conf1.toString());
        assertEquals("Conference.toString() conf2 == getCitation()", conf2.getCitation(), conf2.toString());
        assertEquals("Journal.toString() journal1 == getCitation()", journal1.getCitation(), journal1.toString());

        System.out.println();

        // ----------------------------------------------------
        // a.iii compareTo works
        // - First compare authors (lexicographically, case-insensitive, list-wise)
        // - If authors equal, compare title -> year -> refId
        // ----------------------------------------------------
        int cmpConf1Conf2 = conf1.compareTo(conf2);
        assertTrue("compareTo: conf1 < conf2 by authors", cmpConf1Conf2 < 0);

        // journal1 author "Alan..." vs conf1 first author "Ada..." -> "Ada" < "Alan",
        // so conf1 < journal1
        int cmpConf1J1 = conf1.compareTo(journal1);
        assertTrue("compareTo: conf1 < journal1 by authors", cmpConf1J1 < 0);

        // Create a second journal with exact same authors, same title but later year to
        // test tie-breakers
        Journal journal2 = new Journal(
                "J2",
                "On Computable Numbers, with an Application to the Entscheidungsproblem",
                Arrays.asList("Alan Mathison Turing"),
                1937, // later year
                "Proc. Lond. Math. Soc.",
                42, 3,
                300, 320,
                "Dec.",
                "" // no DOI
        );

        int cmpJ1J2 = journal1.compareTo(journal2);
        assertTrue("compareTo: journal1 (1936) < journal2 (1937) when authors/title same", cmpJ1J2 < 0);

        System.out.println();

        // ----------------------------------------------------
        // a.iv clone deep copy works
        // - Different object identity
        // - Same formatted content
        // ----------------------------------------------------
        Citation conf1Clone = conf1.clone();
        assertTrue("clone: conf1Clone != conf1 (reference)", conf1Clone != conf1);
        assertEquals("clone: conf1Clone string equals conf1 string", conf1.toString(), conf1Clone.toString());

        Citation j1Clone = journal1.clone();
        assertTrue("clone: j1Clone != journal1 (reference)", j1Clone != journal1);
        assertEquals("clone: j1Clone string equals journal1 string", journal1.toString(), j1Clone.toString());

        // getAuthors() returns unmodifiable views; we can check sizes are the same.
        assertEquals("clone: authors size equal (conf1)", conf1.getAuthors().size(), conf1Clone.getAuthors().size());
        assertEquals("clone: authors size equal (journal1)", journal1.getAuthors().size(), j1Clone.getAuthors().size());

        System.out.println("\n========== Tests complete ==========");
    }
}
