import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FlightSearchTest {

    private FlightSearch fs;

    @BeforeEach
    void setUp() {
        fs = new FlightSearch();
    }

    private record Snapshot(int a, int c, int i, String cls, String from, String to, String dep, String ret, boolean emerg) {}

    private Snapshot readState() {
        Integer a = tryIntGetter("getAdults");
        Integer c = tryIntGetter("getChildren");
        Integer i = tryIntGetter("getInfants");
        String cls = tryStringGetter("getSeatClass");
        String from = tryStringGetter("getDepartureAirport");
        String to = tryStringGetter("getDestinationAirport");
        String dep = tryStringGetter("getDepartureDate");
        String ret = tryStringGetter("getReturnDate");
        Boolean emerg = tryBoolGetter("isEmergencyRow");

        try {
            Class<?> clz = fs.getClass();
            if (a == null) a = (Integer) tryField(clz, "adults");
            if (c == null) c = (Integer) tryField(clz, "children");
            if (i == null) i = (Integer) tryField(clz, "infants");
            if (cls == null) cls = (String) tryField(clz, "seatClass");
            if (from == null) from = (String) tryField(clz, "departureAirport");
            if (to == null) to = (String) tryField(clz, "destinationAirport");
            if (dep == null) dep = (String) tryField(clz, "departureDate");
            if (ret == null) ret = (String) tryField(clz, "returnDate");
            if (emerg == null) {
                Object v = tryField(clz, "emergencyRow");
                emerg = v == null ? null : (Boolean) v;
            }
        } catch (Exception ignored) {}

        return new Snapshot(
                a == null ? 0 : a,
                c == null ? 0 : c,
                i == null ? 0 : i,
                cls,
                from,
                to,
                dep,
                ret,
                emerg != null && emerg
        );
    }

    private Integer tryIntGetter(String name) {
        try { return (Integer) fs.getClass().getMethod(name).invoke(fs); } catch (Exception e) { return null; }
    }
    private String tryStringGetter(String name) {
        try { return (String) fs.getClass().getMethod(name).invoke(fs); } catch (Exception e) { return null; }
    }
    private Boolean tryBoolGetter(String name) {
        try { return (Boolean) fs.getClass().getMethod(name).invoke(fs); } catch (Exception e) { return null; }
    }
    private Object tryField(Class<?> clz, String field) {
        try { Field f = clz.getDeclaredField(field); f.setAccessible(true); return f.get(fs); } catch (Exception e) { return null; }
    }

    private void assertStateEquals(Snapshot s, int a, int c, int i, String cls, String from, String to, String dep, String ret, boolean emerg) {
        assertEquals(a, s.a());
        assertEquals(c, s.c());
        assertEquals(i, s.i());
        assertEquals(cls, s.cls());
        assertEquals(from, s.from());
        assertEquals(to, s.to());
        assertEquals(dep, s.dep());
        assertEquals(ret, s.ret());
        assertEquals(emerg, s.emerg());
    }

    private void primeValidState() {
        boolean ok = fs.runFlightSearch(
                2, 2, 0,
                "economy",
                "mel", "pvg",
                "25/12/2030", "30/12/2030",
                false
        );
        assertTrue(ok, "Priming valid state unexpectedly failed");
    }

    @Test
    void cond1_totalPassengers_bounds() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(0, 0, 0, "economy", "mel", "pvg", "25/12/2030", "26/12/2030", false));
        assertEquals(before, readState(), "Attributes must not change on failure");

        assertFalse(fs.runFlightSearch(9, 1, 0, "economy", "mel", "pvg", "25/12/2030", "26/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "25/12/2030", "26/12/2030", false));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "25/12/2030", "26/12/2030", false);
    }

    @Test
    void cond2_children_in_emergency_or_first_invalid() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 1, 0, "economy", "mel", "pvg", "26/12/2030", "27/12/2030", true));
        assertEquals(before, readState());

        assertFalse(fs.runFlightSearch(2, 1, 0, "first", "mel", "pvg", "26/12/2030", "27/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(2, 1, 0, "economy", "mel", "pvg", "26/12/2030", "27/12/2030", false));
        assertStateEquals(readState(), 2, 1, 0, "economy", "mel", "pvg", "26/12/2030", "27/12/2030", false);
    }

    @Test
    void cond3_infants_in_emergency_or_business_invalid() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 0, 1, "economy", "mel", "pvg", "27/12/2030", "28/12/2030", true));
        assertEquals(before, readState());

        assertFalse(fs.runFlightSearch(1, 0, 1, "business", "mel", "pvg", "27/12/2030", "28/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 1, "economy", "mel", "pvg", "27/12/2030", "28/12/2030", false));
        assertStateEquals(readState(), 1, 0, 1, "economy", "mel", "pvg", "27/12/2030", "28/12/2030", false);
    }

    @Test
    void cond4_children_per_adult_bounds() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 3, 0, "economy", "mel", "pvg", "20/12/2030", "23/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 2, 0, "economy", "mel", "pvg", "20/12/2030", "23/12/2030", false));
        assertStateEquals(readState(), 1, 2, 0, "economy", "mel", "pvg", "20/12/2030", "23/12/2030", false);
    }

    @Test
    void cond5_infants_per_adult_bounds() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 0, 2, "economy", "mel", "pvg", "21/12/2030", "23/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(2, 0, 2, "economy", "mel", "pvg", "21/12/2030", "23/12/2030", false));
        assertStateEquals(readState(), 2, 0, 2, "economy", "mel", "pvg", "21/12/2030", "23/12/2030", false);
    }

    @Test
    void cond6_departure_not_past() {
        primeValidState();
        Snapshot before = readState();

        // obviously past (independent of today's real date)
        assertFalse(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "01/01/2020", "05/01/2020", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "20/10/2030", "21/10/2030", false));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "20/10/2030", "21/10/2030", false);
    }

    @Test
    void cond7_strict_date_validation() {
        primeValidState();
        Snapshot before = readState();

        // Non-leap year: 29/02/2026 invalid
        assertFalse(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "29/02/2026", "01/03/2026", false));
        assertEquals(before, readState());

        // Leap year: 29/02/2028 valid
        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "29/02/2028", "01/03/2028", false));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "29/02/2028", "01/03/2028", false);
    }

    @Test
    void cond8_return_not_before_departure() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "25/12/2030", "24/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "25/12/2030", "25/12/2030", false));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "25/12/2030", "25/12/2030", false);
    }

    @Test
    void cond9_seat_class_values() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 0, 0, "eco", "mel", "pvg", "22/12/2030", "23/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 0, "premium economy", "mel", "pvg", "22/12/2030", "23/12/2030", false));
        assertStateEquals(readState(), 1, 0, 0, "premium economy", "mel", "pvg", "22/12/2030", "23/12/2030", false);
    }

    @Test
    void cond10_emergency_row_only_economy() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 0, 0, "first", "mel", "pvg", "24/12/2030", "26/12/2030", true));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "24/12/2030", "26/12/2030", true));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "24/12/2030", "26/12/2030", true);
    }

    @Test
    void cond11_airports_valid_and_distinct() {
        primeValidState();
        Snapshot before = readState();

        assertFalse(fs.runFlightSearch(1, 0, 0, "economy", "xxx", "pvg", "24/12/2030", "26/12/2030", false));
        assertEquals(before, readState());

        assertFalse(fs.runFlightSearch(1, 0, 0, "economy", "mel", "mel", "24/12/2030", "26/12/2030", false));
        assertEquals(before, readState());

        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "24/12/2030", "26/12/2030", false));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "24/12/2030", "26/12/2030", false);
    }

    @Test
    void allValid_four_combinations() {
        assertTrue(fs.runFlightSearch(1, 0, 0, "economy", "mel", "pvg", "22/11/2030", "25/11/2030", true));
        assertStateEquals(readState(), 1, 0, 0, "economy", "mel", "pvg", "22/11/2030", "25/11/2030", true);

        assertTrue(fs.runFlightSearch(2, 2, 0, "economy", "syd", "lax", "10/12/2030", "20/12/2030", false));
        assertStateEquals(readState(), 2, 2, 0, "economy", "syd", "lax", "10/12/2030", "20/12/2030", false);

        assertTrue(fs.runFlightSearch(1, 0, 1, "premium economy", "cdg", "doh", "05/01/2031", "09/01/2031", false));
        assertStateEquals(readState(), 1, 0, 1, "premium economy", "cdg", "doh", "05/01/2031", "09/01/2031", false);

        assertTrue(fs.runFlightSearch(3, 0, 0, "first", "del", "pvg", "15/02/2031", "18/02/2031", false));
        assertStateEquals(readState(), 3, 0, 0, "first", "del", "pvg", "15/02/2031", "18/02/2031", false);
    }
}
