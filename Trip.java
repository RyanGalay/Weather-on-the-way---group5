import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.io.PrintWriter;
import java.io.File;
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
            // end of trip info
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
						int city1Timezone = Integer.parseInt(
							fileReader.nextLine());
						fileReader.nextLine(); // Skip -

						// Read second city
						fileReader.nextLine(); // Skip +City
						String city2Name = fileReader.nextLine();
						int city2Timezone = Integer.parseInt(
							fileReader.nextLine());
						fileReader.nextLine(); // Skip -

						// Read travel time
						int interval = Integer.parseInt(
							fileReader.nextLine());

						fileReader.nextLine(); // Skip !

						// Add origin if this is the first segment
						if (currentTrip.cities.isEmpty())
						{
							currentTrip.addOrigin(city1Name);
							currentTrip.prevCity.timezone = city1Timezone;
						}

						// Add destination city and segment
						currentTrip.addCity(city2Name, interval,
							city2Timezone);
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

    public void calculateTimes()
    {
		double time = start;
        double tempTZ;
        
        for (tripSegment segment : segments)
        {
            //add time between cities
            time = time + segment.interval;
            
            //check for stop
            if(segment.city2.stop == true)
            {
                time = time + segment.city2.stopLength;   
            }
            
            //compare and add timezone changes
            tempTZ = (segment.city1.timezone - segment.city2.timezone) * -1;
            if(tempTZ != 0)
            {
                time = time + tempTZ;
            }
            
            //set arrival time for city
            segment.city2.setArrivalTime(time);
        }
    }
    
    // Create a fresh, empty weather plan for the next forecast request.
    public void initForecastPlan()
    {
        plan = new weatherPlan();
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
