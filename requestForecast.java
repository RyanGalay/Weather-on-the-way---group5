
/****************************************
 * method to get forecast deatails
 * will be part of the coordinator
 *
 * Nov 29 2026
 *
 * Ryan Galay
 ****************************************/

public class requestForecast
{
    public String requestForecast(int startTime, Trip trip)
    {
        // use calculate times
        // use initForecastPlan
        trip.getForecast("Weather Canada");
        String display = trip.prepDisplay();
        return display;
    }
}