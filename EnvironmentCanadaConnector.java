import java.time.LocalDateTime;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/*********************************************
 * EnvironmentCanadaConnector class
 * 
 * @author Anyanwu Benedict Chukwuemeka
 * @version Dec 7, 2026
 ********************************************/

public class EnvironmentCanadaConnector 
{
    // Reuse an HTTP client for requests to Environment Canada.
    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    // Check whether Environment Canada has a forecast location for the city.
    public boolean isCityAvailable(String cityName)
    {
        try
        {
            // Request and read the list of matching forecast locations.
            String response = getCityForecastData(cityName);
            JsonObject result = JsonParser.parseString(response).getAsJsonObject();
            JsonArray cities = result.getAsJsonArray("features");

            // Report a response that does not contain the expected city list.
            if (cities == null)
            {
                throw new IllegalStateException(
                    "Environment Canada returned an invalid city response."
                );
            }

            // A matching location means the city is available.
            return !cities.isEmpty();
        }
        catch (com.google.gson.JsonParseException | UnsupportedOperationException e)
        {
            throw new IllegalStateException(
                "Environment Canada returned an invalid city response.", e
            );
        }
    }

    // Retrieve Environment Canada's forecast data for the supplied city name.
    public String getCityForecastData(String cityName)
    {
        // Check that a city name was supplied.
        if (cityName == null || cityName.isBlank())
        {
            throw new IllegalArgumentException("A city name is required.");
        }

        // Encode the city name so it can be included safely in the request URL.
        String encodedName = URLEncoder.encode(
            cityName.trim(), StandardCharsets.UTF_8
        );

        URI uri = URI.create(
            "https://api.weather.gc.ca/collections/"
            + "citypageweather-realtime/items?name.en="
            + encodedName + "&limit=10&f=json"
        );

        // Request the forecast data from Environment Canada.
        HttpRequest request = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofSeconds(20))
            .header("Accept", "application/geo+json, application/json")
            .GET()
            .build();

        try
        {
            // Return the response only when the service reports success.
            HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            if (response.statusCode() != 200)
            {
                throw new IllegalStateException(
                    "Environment Canada returned HTTP " + response.statusCode()
                );
            }

            return response.body();
        }
        catch (IOException e)
        {
            throw new IllegalStateException(
                "Could not connect to Environment Canada.", e
            );
        }
        catch (InterruptedException e)
        {
            // Preserve the interruption for the code that called this method.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Forecast request was interrupted.", e);
        }
    }

    // Return the precipitation probability for the destination's forecast hour.
    public int getForecast(String cityName, LocalDateTime arrivalTime)
    {
        // Require both a destination and an arrival time.
        if (cityName == null || cityName.isBlank() || arrivalTime == null)
        {
            throw new IllegalArgumentException(
                "A city name and arrival time are required."
            );
        }

        // Use the arrival hour, or the next hour when arrival is between hours.
        LocalDateTime forecastHour = arrivalTime.truncatedTo(ChronoUnit.HOURS);

        if (!forecastHour.equals(arrivalTime))
        {
            forecastHour = forecastHour.plusHours(1);
        }

        // Treat the trip's date and time as UTC for comparison with the API.
        Instant forecastInstant = forecastHour.toInstant(ZoneOffset.UTC);

        // Retrieve and read the city forecast response.
        String response = getCityForecastData(cityName);
        JsonObject result = JsonParser.parseString(response).getAsJsonObject();
        JsonArray cities = result.getAsJsonArray("features");

        // Stop when the service cannot identify exactly one matching city.
        if (cities == null || cities.isEmpty())
        {
            throw new IllegalArgumentException(
                "Environment Canada did not find the city: " + cityName
            );
        }

        /**
         * For now we are assuming all cities are the same so i'm commenting this out
         * 
         * - Benedict; Dec 8, 2026
         */
        // // Return if more than one cities with the same name
        // if (cities.size() != 1
        //     || (result.has("numberMatched")
        //         && result.get("numberMatched").getAsInt() != 1))
        // {
        //     throw new IllegalArgumentException(
        //         "More than one forecast location matches: " + cityName
        //     );
        // }

        // Find the hourly forecasts for the matching city.
        JsonObject city = cities.get(0).getAsJsonObject();
        JsonObject properties = city.getAsJsonObject("properties");
        JsonObject forecastGroup = properties.getAsJsonObject("hourlyForecastGroup");

        if (forecastGroup == null || !forecastGroup.has("hourlyForecasts"))
        {
            throw new IllegalStateException(
                "Hourly forecasts are unavailable for " + cityName
            );
        }

        JsonArray hourlyForecasts = forecastGroup.getAsJsonArray("hourlyForecasts");

        // Find the forecast whose UTC timestamp matches the requested hour.
        for (JsonElement item : hourlyForecasts)
        {
            JsonObject hourlyForecast = item.getAsJsonObject();
            Instant timestamp = Instant.parse(
                hourlyForecast.get("timestamp").getAsString()
            );

            if (timestamp.equals(forecastInstant))
            {
                // Read the probability of precipitation from the matching hour.
                JsonObject precipitation = hourlyForecast.getAsJsonObject("lop");

                if (precipitation == null || !precipitation.has("value"))
                {
                    throw new IllegalStateException(
                        "Precipitation probability is unavailable for " + cityName
                    );
                }

                JsonObject values = precipitation.getAsJsonObject("value");

                if (values == null || !values.has("en")
                    || values.get("en").isJsonNull())
                {
                    throw new IllegalStateException(
                        "Precipitation probability is unavailable for " + cityName
                    );
                }

                return values.get("en").getAsInt();
            }
        }

        // Report when the requested hour is outside the available hourly forecast.
        throw new IllegalArgumentException(
            "No hourly forecast is available for " + cityName
            + " on " + forecastHour.format(DateTimeFormatter.ofPattern(
            "MMM d, uuuu 'at' h:mm a", Locale.ENGLISH)) + " UTC."
        );
    }
}
