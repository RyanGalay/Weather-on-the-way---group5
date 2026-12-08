import java.util.ArrayList;
import java.time.LocalDateTime;
import java.io.File;
import java.io.IOException;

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

    // Save the current trip using the requested file name.
    public void saveTrip(String fileName) throws IOException
    {
        // Require a current trip before attempting to save.
        if (trip == null)
        {
            throw new IllegalStateException("Create a trip before saving.");
        }

        trip.saveTrip(fileName);
    }

    public void loadTrip(File file) throws IOException
    {
        // Read the selected file before replacing the current trip.
        ArrayList<Trip> trips = Trip.loadTrip(file);

        // Require one complete trip with an origin.
        if (trips.size() != 1 || trips.get(0).cities.isEmpty())
        {
            throw new IOException("The file must contain one trip with an origin.");
        }

        // Make the loaded trip the current trip.
        trip = trips.get(0);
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
