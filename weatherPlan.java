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
    // array lists
    ArrayList<double> temps;
    ArrayList<String> weather;

    public weatherPlan()
    {
        temps = new ArrayList<>();
        weather = new ArrayList<>();
    }

    // getter methods may be unnecessary, but they're here
    public ArrayList<double> getTemps()
    {
        return temps;
    }

    public ArrayList<int> getWeather()
    {
        return weather;
    }
}