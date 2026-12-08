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
    public Trip trip;

    public Coordinator()
    {
        environmentCanadaConnector = new EnvironmentCanadaConnector();
    }

    public void startTrip(String name)
    {
        // create trip with input name
        trip = new Trip(name);
    }

    // Check a city with Environment Canada before adding it to a trip.
    public boolean isCityAvailable(String name)
    {
        return environmentCanadaConnector.isCityAvailable(name);
    }

    public boolean addOrigin(String name)
    {
        // check if city exists in weather services
        boolean success = isCityAvailable(name);

        // if city exists
        if(success)
        {
            trip.addOrigin(name);
        }

        return success;
    }

    public boolean addCity(String name, int travelTime, int tzChange)
    {
        // check if city exists in weather services
        boolean success = isCityAvailable(name);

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
        ArrayList<Trip> trips = Trip.loadTrip();

        // search for desired trip in list
        for(i = 0; i < trips.size(); i++)
        {
            // Compare the saved trip's name with the requested name.
            if (trips.get(i).name.equals(name))
            {
                // set current trip to trip at index
                trip = trips.get(i);
            }
        }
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
