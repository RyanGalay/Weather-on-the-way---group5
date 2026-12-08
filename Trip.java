
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.NoSuchElementException;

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

    // Save the trip to a new file selected by the user.
    public void saveTrip(String fileName) throws IOException
    {
        // Create the file only if it does not already exist.
        try (BufferedWriter writer = Files.newBufferedWriter(
            Path.of(fileName),
            StandardOpenOption.CREATE_NEW,
            StandardOpenOption.WRITE))
        {
            // Write the start of the trip and its name.
            writer.write("{\n");
            writer.write(name + "\n");

            // Preserve the origin when the trip has no segments yet.
            if (segments.isEmpty() && !cities.isEmpty())
            {
                writer.write("&origin:\n");
                writer.write(cities.get(0).name + "\n");
            }

            // Write each route segment.
            for (tripSegment segment : segments)
            {
                writer.write(segment.toString());
            }

            // Write each stop's route position and duration.
            for (int i = 0; i < cities.size(); i++)
            {
                City city = cities.get(i);

                if (city.stop)
                {
                    writer.write("&stop:\n");
                    writer.write(i + "\n");
                    writer.write(city.stopLength + "\n");
                }
            }

            // Mark the end of the saved trip.
            writer.write("}\n");
        }
    }

    // Check a required marker in the saved trip.
    private static void expectSavedLine(Scanner reader, String expected)
        throws IOException
    {
        if (!reader.nextLine().equals(expected))
        {
            throw new IOException("Invalid saved trip format.");
        }
    }

    // Read trips from the file selected by the user.
    public static ArrayList<Trip> loadTrip(File file) throws IOException
    {
        ArrayList<Trip> trips = new ArrayList<>();
        String line;
        Trip currentTrip;

        try (Scanner fileReader = new Scanner(file, StandardCharsets.UTF_8.name()))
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
                            expectSavedLine(fileReader, "+City"); // Skip +City
                            String city1Name = fileReader.nextLine();
                            int city1Timezone = parseSavedInteger(fileReader.nextLine());
                            expectSavedLine(fileReader, "-"); // Skip -

                            // Read second city
                            expectSavedLine(fileReader, "+City"); // Skip +City
                            String city2Name = fileReader.nextLine();
                            int city2Timezone = parseSavedInteger(fileReader.nextLine());
                            expectSavedLine(fileReader, "-"); // Skip -

                            // Read travel time
                            double interval = Double.parseDouble(fileReader.nextLine());

                            expectSavedLine(fileReader, "!"); // Skip !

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
                        else if (line.equals("&origin:"))
                        {
                            // Restore the origin of a trip that has no segments.
                            currentTrip.addOrigin(fileReader.nextLine());
                        }
                        else if (line.equals("&stop:"))
                        {
                            // Read the saved route position and stop duration.
                            int cityIndex = Integer.parseInt(fileReader.nextLine());
                            int duration = Integer.parseInt(fileReader.nextLine());

                            // Restore the stop on the matching city in the route.
                            currentTrip.addStop(cityIndex, duration);
                        }
                        else
                        {
                            // Report a record that the loader does not recognize.
                            throw new IOException("Unrecognized record in saved trip.");
                        }

                        line = fileReader.nextLine();
                    }

                    // Add completed trip to ArrayList
                    trips.add(currentTrip);
                }
                else
                {
                    // Report text that does not begin a saved trip.
                    throw new IOException("Invalid saved trip format.");
                }
            }

            // Report an error encountered while reading the file.
            if (fileReader.ioException() != null)
            {
                throw fileReader.ioException();
            }
        }
        catch (NoSuchElementException | IllegalArgumentException | IndexOutOfBoundsException | ArithmeticException e)
        {
            // Report incomplete records and invalid saved values.
            throw new IOException("The saved trip is incomplete or invalid.", e);
        }

        return trips;
    }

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
