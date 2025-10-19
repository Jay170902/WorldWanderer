import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Set;

public class FlightSearch {

    private int adults, children, infants;
    private String seatClass, departureAirport, destinationAirport;
    private String departureDate, returnDate;
    private boolean emergencyRow;

    private static final List<String> VALID_CLASSES =
            List.of("economy", "premium economy", "business", "first");
    private static final Set<String> VALID_AIRPORTS =
            Set.of("syd","mel","lax","cdg","del","pvg","doh");
    private static final DateTimeFormatter STRICT_DMY =
            new DateTimeFormatterBuilder()
                    .parseStrict().appendPattern("dd/MM/uuuu")
                    .toFormatter().withResolverStyle(ResolverStyle.STRICT);

    public boolean runFlightSearch(int adults, int children, int infants,
                                   String seatClass, String from, String to,
                                   String depDate, String retDate,
                                   boolean emergencyRow) {

        int total = adults + children + infants;
        if (total < 1 || total > 9) return false;

        if (!VALID_CLASSES.contains(seatClass)) return false;

        if (emergencyRow && !"economy".equals(seatClass)) return false;

        if (!VALID_AIRPORTS.contains(from) || !VALID_AIRPORTS.contains(to) || from.equals(to)) return false;

        final LocalDate dep, ret;
        try {
            dep = LocalDate.parse(depDate, STRICT_DMY);
            ret = LocalDate.parse(retDate, STRICT_DMY);
        } catch (Exception e) { return false; }

        if (dep.isBefore(LocalDate.now())) return false;
        if (ret.isBefore(dep)) return false;

        if (children > 0) {
            if (emergencyRow) return false;
            if ("first".equals(seatClass)) return false;
        }

        if (infants > 0) {
            if (emergencyRow) return false;
            if ("business".equals(seatClass)) return false;
        }

        if (adults * 2 < children) return false;

        if (infants > adults) return false;

        this.adults = adults;
        this.children = children;
        this.infants = infants;
        this.seatClass = seatClass;
        this.departureAirport = from;
        this.destinationAirport = to;
        this.departureDate = depDate;
        this.returnDate = retDate;
        this.emergencyRow = emergencyRow;
        return true;
    }

    public int getAdults() { return adults; }
    public int getChildren() { return children; }
    public int getInfants() { return infants; }
    public String getSeatClass() { return seatClass; }
    public String getDepartureAirport() { return departureAirport; }
    public String getDestinationAirport() { return destinationAirport; }
    public String getDepartureDate() { return departureDate; }
    public String getReturnDate() { return returnDate; }
    public boolean isEmergencyRow() { return emergencyRow; }
}
