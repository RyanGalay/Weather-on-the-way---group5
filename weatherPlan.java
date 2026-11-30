import java.util.ArrayList;
/****************************************
 * weatherPlan object and related methods
 *
 * Nov 27 2026
 *
 * Ryan Galay
 ****************************************/

public class weatherPlan
{
    // array lists (weather info for origin city is not included)
    // temps may not be needed
    ArrayList<Double> temps = new ArrayList<>();;
    ArrayList<String> weather = new ArrayList<>();;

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

    // Returns the hard coded weather plan
    @Override
    public String toString()
    {
        return "Moncton - arrival time 10:30am - 30% chance of rain\n Halifax - arrival time 1:20pm - 10% chance of rain.";
    }
}