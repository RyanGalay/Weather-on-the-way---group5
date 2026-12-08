import java.util.ArrayList;
import java.time.LocalDateTime;

/****************************************************
 * Coordinator class
 * 
 * @author Anyanwu Benedict Chukwuemeka, Ryan Galay
 * @version Dec 7, 2026
 ***************************************************/


public class Coordinator 
{
    private final EnvironmentCanadaConnector environmentCanadaConnector;
    private final WeatherNetworkConnector weatherNetworkConnector;
    public Trip trip;

    public Coordinator()
    {
        environmentCanadaConnector = new EnvironmentCanadaConnector();
        weatherNetworkConnector = new WeatherNetworkConnector();
    }

    public void startTrip(String name)
    {
        // create trip with input name
        trip = new Trip(name);
    }

    public boolean addOrigin(String name)
    {
        // default false to avoid mistakes
        boolean success = false;

        // check if city exists in weather services

        // if city exists
        if(success)
        {
            trip.addOrigin(name);
        }

        return success;
    }

    public boolean addCity(String name, int travelTime, int tzChange)
    {
        // default false to avoid mistakes
        boolean success = false;

        // check if city exists in weather services

        // if city exists
        if(success)
        {
            trip.addCity(name, travelTime, tzChange);
        }

        return success;
    }

    public void addStop(String name, int duration)
    {
        // replace 0 with name when addStop better represents sequence diagram
        trip.addStop(0, duration);
    }

    public void saveTrip()
    {
        // call save trip in trip
        trip.saveTrip();
    }

    public void loadTrip(String name)
    {
        // revieve list of loaded trips
        int i;
        ArrayList<Trip> trips = trip.loadTrip();

        // search for desired trip in list
        for(i = 0; i < trips.size(); i++)
        {
            // if trip at index is desired trip
            if(trips.get(i).equals(name))
            {
                // set current trip to trip at index
                trip = trips.get(i);
            }
        }
    }

    public void reverseTrip()
    {
        // call reverse trip
        trip.reverseTrip();
    }

    public void specPercVar(double var)
    {

    }

    // Prepare and return the forecast plan for the current trip.
    public String requestForecast(LocalDateTime startTime)
    {
        // Require a trip and a start date and time before requesting forecasts.
        if (trip == null || startTime == null)
        {
            throw new IllegalStateException("Create a trip and provide a start date and time first.");
        }

        // Calculate each destination's arrival date and time.
        trip.calculateTimes(startTime);

        // Create a fresh plan for this forecast request.
        trip.initForecastPlan();

        // Retrieve the precipitation forecast for each destination.
        trip.getForecast(environmentCanadaConnector);

        // Return the prepared plan text for the UI to display.
        return trip.prepDisplay();
    }
}
