import java.util.ArrayList;
import java.util.Scanner;
/****************************************
 * Trip object and related methods
 *
 * Nov 27 2026
 *
 * Ryan Galay
 ****************************************/

public class Trip
{
    // variables
    ArrayList<tripSegment> segments;
    ArrayList<City> cities;
    weatherPlan plan;
    String name;
    City prevCity;

    // constructor
    public Trip(String name)
    {
        segments = new ArrayList<>();
        cities = new ArrayList<>();
        plan = new weatherPlan();
        this.name = name;
    }

    public void addOrigin(String cityName)
    {

    }

    public void addCity(String cityName, int travelTime, int tzChange)
    {

    }

    public void addStop(String cityName, int duration)
    {

    }

    public void saveTrip()
    {

    }

    // replace void with "trip info to display"
    public void loadTrip(/* scanner? */)
    {

    }

    // may not need arguments or return type
    public Trip reverseTrip(Trip trip)
    {
        return trip;
    }

    public void calculateTimes()
    {

    }

    public void initForecastPlan()
    {

    }

    // method to retrieve weather information for whole trip
    public void getForecast(String service)
    {
        int i;

        // for each city
        for(i = 1; i < cities.size(); i++)
        {
            if(cities.get(i).name == "Moncton")
            {
                plan.weather.add("30% chance of rain");
            }
            else if (cities.get(i).name == "Halifax")
            {
                plan.weather.add("10% chance of rain");
            }
        }
    }

    // Returns the current current forecast
    public String prepDisplay()
    {
        return prepDisplay.prepare(plan);
    }
}