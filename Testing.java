import java.time.LocalDateTime;

/*****************************************************
 * Testing
 * 
 * Test trip timing without modifying the saved trips file.
 * 
 * @author Anyanwu Benedict Chukwuemeka
 * @version Dec 8, 2026
 ****************************************************/

public class Testing
{
    // Test trip timing without modifying the saved trips file.
    public static void main(String[] args)
    {
        // Create a trip with two destinations and a stop.
        Trip trip = new Trip("test");
        trip.addOrigin("Saint John");
        trip.addCity("Moncton", 90, 0);
        trip.addCity("Halifax", 150, 0);
        trip.addStop(1, 20);

        // Calculate arrivals from the selected start time.
        trip.calculateTimes(LocalDateTime.of(2026, 12, 15, 9, 0));

        LocalDateTime moncton = trip.cities.get(1).getForecastArrivalTime();
        LocalDateTime halifax = trip.cities.get(2).getForecastArrivalTime();

        // Check the calculated arrival times.
        if (!moncton.equals(LocalDateTime.of(2026, 12, 15, 10, 30))
            || !halifax.equals(LocalDateTime.of(2026, 12, 15, 13, 20)))
        {
            throw new AssertionError("Arrival time calculation failed.");
        }

        System.out.println("Arrival time test passed.");
    }
}