import java.io.FileNotFoundException;
import java.io.PrintWriter;
/********************************************************
 * method to save trip information to file - NOT FINAL
 *
 * Nov 27 2026
 *
 * Ryan Galay
 *******************************************************/

public class saveTrip
{
    public saveTrip(Trip trip)
    {
        int i;
        // save trip information to "Save.txt"
        try (PrintWriter writer = new PrintWriter("Save.txt"))
        {
            // define start of trip
            writer.println("{");

            // print all info in segments (maybe trip segment could use a print method)
            for(i = 0; i < trip.segments.size(); i++)
            {
                writer.printf("\n");
            }

            // print all info in cities (maybe city could use a print method)
            for(i = 0; i < trip.cities.size(); i++)
            {
                writer.printf("\n");
            }

            // all info for temps
            for(i = 0; i < trip.weatherPlan.temps.size(); i++)
            {
                writer.printf("\n");
            }

            // all info for weather
            for(i = 0; i < trip.weatherPlan.weather.size(); i++)
            {
                writer.printf("\n");
            }

            // print start time
            writer.printf("%d\n", trip.startTime);

            // print variability
            writer.printf("%lf\n", trip.variability);

            writer.println("}");
        }
        catch (FileNotFoundException e)
        {
            System.out.println("file not found: " + e.getMessage());
        }
    }
}