import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.io.PrintWriter;
import java.io.File;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/****************************************
 * Trip object and related methods
 *
 *
 * @uthor Ryan Galay, Anyanwu Benedict Chukwuemeka
 * @version Dec 7, 2026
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
        // create city and add to arraylist
        City tempCity = new City(cityName, tzChange);
        cities.add(tempCity);

        // create tripsegment and add to arraylist
        tripSegment segment = new tripSegment(prevCity, tempCity);
        segment.setInterval(travelTime);
        segments.add(segment);

        // set previous city to new last city
        prevCity = tempCity;
    }

    public void addStop(int arrayIndex, int duration)
    {
        cities.get(arrayIndex).setStop(duration);
    }

    // method to save trip info to file -- CHANGE TO MAKE APPEND RATHER THSN REPLACE --
    public void saveTrip()
    {
        int i;
        // save trip information to "Save.txt"
        try (PrintWriter writer = new PrintWriter("Save.txt"))
        {
            // define start of trip
            writer.println("{");

            // print name of trip
            writer.printf("%s\n", name);

            // print all info in segments
            for(i = 0; i < segments.size(); i++)
            {
                writer.printf("%s", segments.get(i).toString());
            }

            // Save the route position and duration of each stop.
            for (i = 0; i < cities.size(); i++)
            {
                City city = cities.get(i);

                if (city.stop)
                {
                    writer.println("&stop:");
                    writer.println(i);
                    writer.println(city.stopLength);
                }
            }
            
            // end of trip info
            writer.println("}");
        }
        catch (FileNotFoundException e)
        {
            System.out.println("file not found: " + e.getMessage());
        }
    }

    public static ArrayList<Trip> loadTrip()
    {
        ArrayList<Trip> trips = new ArrayList<>();
        String line;
        Trip currentTrip;

        try (Scanner fileReader = new Scanner(new File("Save.txt")))
        {
            while (fileReader.hasNextLine())
            {
                if (fileReader.nextLine().equals("{"))
                {
                            // Create trip using saved name
                    currentTrip = new Trip(fileReader.nextLine());

                    line = fileReader.nextLine();

                    while (!line.equals("}"))
                    {
                        if (line.equals("&tripSegment:"))
                        {
                            // Read first city
                            fileReader.nextLine(); // Skip +City
                            String city1Name = fileReader.nextLine();
                            int city1Timezone = parseSavedInteger(
                                fileReader.nextLine());
                            fileReader.nextLine(); // Skip -

                            // Read second city
                            fileReader.nextLine(); // Skip +City
                            String city2Name = fileReader.nextLine();
                            int city2Timezone = parseSavedInteger(
                                fileReader.nextLine());
                            fileReader.nextLine(); // Skip -

                            // Read travel time
                            double interval = Double.parseDouble(
                                fileReader.nextLine());

                            fileReader.nextLine(); // Skip !

                            // Add origin if this is the first segment
                            if (currentTrip.cities.isEmpty())
                            {
                                currentTrip.addOrigin(city1Name);
                                currentTrip.prevCity.timezone = city1Timezone;
                            }

                            // Add destination city and segment
                            currentTrip.addCity(city2Name, 0,
                                city2Timezone);

                            // Restore the saved interval without losing its decimal value.
                            currentTrip.segments.get(currentTrip.segments.size() - 1)
                                .setInterval(interval);
                        }
                        else if (line.equals("&stop:"))
                        {
                            // Read the saved route position and stop duration.
                            int cityIndex = Integer.parseInt(fileReader.nextLine());
                            int duration = Integer.parseInt(fileReader.nextLine());

                            // Restore the stop on the matching city in the route.
                            currentTrip.addStop(cityIndex, duration);
                        }

                        line = fileReader.nextLine();
                    }

                    // Add completed trip to ArrayList
                    trips.add(currentTrip);
                }
            }
        }
        catch (FileNotFoundException e)
        {
            System.out.println("file not found: " + e.getMessage());
        }

        return trips;
    }

    // may not need arguments or return type
    public Trip reverseTrip()
    {
        Trip trip = new Trip(name);
        return trip;
    }

    /**
     * 
     * Old calculateTimes() 
     * 
     */
    // public void calculateTimes()
    // {
	// 	double time = start;
    //     double tempTZ;
        
    //     for (tripSegment segment : segments)
    //     {
    //         //add time between cities
    //         time = time + segment.interval;
            
    //         //check for stop
    //         if(segment.city2.stop == true)
    //         {
    //             time = time + segment.city2.stopLength;   
    //         }
            
    //         //compare and add timezone changes
    //         tempTZ = (segment.city1.timezone - segment.city2.timezone) * -1;
    //         if(tempTZ != 0)
    //         {
    //             time = time + tempTZ;
    //         }
            
    //         //set arrival time for city
    //         segment.city2.setArrivalTime(time);
    //     }
    // }

    // Calculate and store the arrival date and time for each destination.
    public void calculateTimes(LocalDateTime start)
    {
        LocalDateTime currentTime = start;

        for (tripSegment segment : segments)
        {
            // Add the segment's travel time, which is stored in minutes.
            long travelSeconds = Math.round(segment.interval * 60);
            currentTime = currentTime.plusSeconds(travelSeconds);

            // Record arrival before spending any stop time in the city.
            segment.city2.setForecastArrivalTime(currentTime);

            // Add the stop duration before travelling to the next city.
            if (segment.city2.stop)
            {
                currentTime = currentTime.plusMinutes(segment.city2.stopLength);
            }
        }
    }
    
    // Create a fresh, empty weather plan for the next forecast request.
    public void initForecastPlan()
    {
        plan = new weatherPlan();
    }

    // Retrieve and store a forecast for each destination after the origin.
    public void getForecast(EnvironmentCanadaConnector connector)
    {
        for (int i = 1; i < cities.size(); i++)
        {
            City city = cities.get(i);
            LocalDateTime arrivalTime = city.getForecastArrivalTime();

            // Require an arrival time before requesting this city's forecast.
            if (arrivalTime == null)
            {
                throw new IllegalStateException("Calculate arrival times before requesting a forecast for " + city.name);
            }

            // Request the rain percentage and add it to the weather plan.
            int chanceOfRain = connector.getForecast(city.name, arrivalTime);
            plan.addEntry(city.name, arrivalTime, chanceOfRain);
        }
    }

    // Read an integer stored in either integer or decimal form.
    private static int parseSavedInteger(String value)
    {
        return new BigDecimal(value).intValueExact();
    }

    // Returns the current current forecast
    public String prepDisplay()
    {
        return prepDisplay.prepare(plan);
    }
}
