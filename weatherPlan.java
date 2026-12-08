import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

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

    // Convert the forecast entries into text for the UI to display.
    @Override
    public String toString()
    {
        // Set the format for each destination's arrival date and time.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, uuuu 'at' h:mm a", Locale.ENGLISH);
        StringBuilder display = new StringBuilder();

        // Add one line for each destination in the forecast plan.
        for (ForecastEntry entry : forecastEntries)
        {
            // Separate each destination from the previous one.
            if (display.length() > 0)
            {
                display.append("\n");
            }

            // Show the calculated arrival and its precipitation forecast.
            display.append(entry.cityName)
                .append(" - arrival ")
                .append(entry.arrivalTime.format(formatter))
                .append(" UTC - ")
                .append(entry.chanceOfRain)
                .append("% chance of precipitation");
        }

        return display.toString();
    }
}