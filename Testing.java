public class Testing
{
    public static void main(String[] args)
    {
        Trip trip = new Trip("test");
        trip.addOrigin("city1");
        trip.addCity("city2", 90, 0);
        trip.addCity("city3", 120, 0);
        trip.addCity("city3", 150, 0);
        trip.addCity("city4", 180, 0);

        trip.saveTrip();
    }
}