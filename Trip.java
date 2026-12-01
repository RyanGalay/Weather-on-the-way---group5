import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.io.PrintWriter;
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
        prevCity = new City(cityName, 0);
        cities.add(prevCity);
    }

    public void addCity(String cityName, int travelTime, int tzChange)
    {
        City tempCity = new City(cityName, tzChange);
        cities.add(tempCity);
        tripSegment segment = new tripSegment(prevCity, tempCity);
        prevCity = tempCity;
    }

    public void addStop(int arrayIndex, int duration)
    {
        cities.get(arrayIndex).setStop(duration);
    }

    public void saveTrip(Trip trip)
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

            // info of arraylists in weatherplan

            // print start time
            writer.printf("%d\n", trip.name);


            writer.println("}");
        }
        catch (FileNotFoundException e)
        {
            System.out.println("file not found: " + e.getMessage());
        }
    }

    public ArrayList<Trip> loadTrip()
    {
        ArrayList<Trip> trips = new ArrayList<>();
        ArrayList<String> tripInfo = new ArrayList<>();
        String line;
        int startTime;
        double variability;
        Trip currentTrip;

        //try (Scanner fileReader = new Scanner(new File("Save.txt")))
        //{
        //    while (fileReader.hasNextLine())
        //    {
        //        line = reader.nextLine();
        //
        //        if (line.equals("{"))
        //            {
        //                while (fileReader.hasNextLine())
        //                {
        //                    line = reader.nextLine();
        //
        //                    if (line.equals("}"))
        //                    {
        //                        break;
        //                    }
        //
        //                    tripInfo.add(line);
        //                }

        // get Trip Segments here

        // get Cities here

        // get Temps here

        // get weather info here

        //separating start time
        //                startTime = Integer.parseInt
        //                    (tripInfo.get(tripInfo.size() - 2));

        // separating variability
        //                double variability = Double.parseDouble
        //                    (tripInfo.get(tripInfo.size() - 1));

        // construct trip object here

        // add new object to arrayList
        //            }
        //    }
        //}
        //catch (FileNotFoundException e)
        //{
        // some sort of error message to UI here
        //}

        return trips;
        //}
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
