
public class MainApp {
    public static void main(String[] args) {
        FlightSearch search = new FlightSearch();

        System.out.println("===== WORLDWANDERER Flight Search Demo =====\n");

        boolean result1 = search.runFlightSearch(
                2,
                1,
                0,
                "economy",
                "mel",
                "pvg",
                "25/12/2030",
                "30/12/2030",
                false
        );

        System.out.println("Test 1 - Valid input → " + result1);
        if (result1) {
            System.out.println("  Adults: " + search.getAdults());
            System.out.println("  Children: " + search.getChildren());
            System.out.println("  Seat class: " + search.getSeatClass());
            System.out.println("  From: " + search.getDepartureAirport() + " → " + search.getDestinationAirport());
            System.out.println("  Dates: " + search.getDepartureDate() + " - " + search.getReturnDate());
            System.out.println("  Emergency Row: " + search.isEmergencyRow());
        }

        boolean result2 = search.runFlightSearch(
                1,
                0,
                0,
                "economy",
                "mel",
                "pvg",
                "30/12/2030",
                "25/12/2030",
                false
        );

        System.out.println("\nTest 2 - Invalid return date → " + result2);
        if (!result2) {
            System.out.println("   Validation failed, attributes unchanged.");
        }

        boolean result3 = search.runFlightSearch(
                1,
                1,
                0,
                "economy",
                "mel",
                "pvg",
                "25/12/2030",
                "30/12/2030",
                true
        );

        System.out.println("\nTest 3 - Child in emergency row → " + result3);
        if (!result3) {
            System.out.println("  ✖ Validation failed, attributes unchanged.");
        }

        boolean result4 = search.runFlightSearch(
                1,
                0,
                0,
                "economy",
                "mel",
                "pvg",
                "25/12/2030",
                "30/12/2030",
                true
        );

        System.out.println("\nTest 4 - Emergency row allowed (economy only, no child/infant) → " + result4);
        if (result4) {
            System.out.println(" Attributes updated successfully:");
            System.out.println("  " + search);
        }

        System.out.println("\n===== End of Demo =====");
    }
}
