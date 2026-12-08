import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;

/****************************************
 * weatherPlan object and related methods
 *
 * @uthor Ryan Galay, Anyanwu Benedict Chukwuemeka
 * @version Dec 7, 2026
 ****************************************/

public class weatherPlan
{
    // array lists (weather info for origin city is not included)
    // temps may not be needed
    ArrayList<Double> temps = new ArrayList<>();
    ArrayList<String> weather = new ArrayList<>();

    // Store the forecast entries for each destination in the trip.
    private final ArrayList<ForecastEntry> forecastEntries = new ArrayList<>();

    public weatherPlan()
    {
    }

    // getter methods may be unnecessary, but they're here
    public ArrayList<Double> getTemps()
    {
        return temps;
    }

    public ArrayList<String> getWeather()
    {
        return weather;
    }

    // Add one destination's arrival time and rain forecast to the plan.
    public void addEntry(String cityName, LocalDateTime arrivalTime, int chanceOfRain)
    {
        forecastEntries.add(new ForecastEntry(cityName, arrivalTime, chanceOfRain));
    }

    // Provide the entries for the display preparation feature.
    public List<ForecastEntry> getForecastEntries()
    {
        return List.copyOf(forecastEntries);
    }

    // Keep the information associated with one destination together.
    public static class ForecastEntry
    {
        public final String cityName;
        public final LocalDateTime arrivalTime;
        public final int chanceOfRain;

        // Create an entry from the destination and its forecast.
        public ForecastEntry(String cityName, LocalDateTime arrivalTime, int chanceOfRain)
        {
            this.cityName = cityName;
            this.arrivalTime = arrivalTime;
            this.chanceOfRain = chanceOfRain;
        }
    }

    // Returns the hard coded weather plan
    @Override
    public String toString()
    {
        return "Moncton - arrival time 10:30am - 30% chance of rain\n Halifax - arrival time 1:20pm - 10% chance of rain.";
    }
}