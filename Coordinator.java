/*********************************************
 * Coordinator class
 * 
 * @author Anyanwu Benedict Chukwuemeka
 * @version Nov 29, 2026
 ********************************************/


public class Coordinator 
{
    private final EnvironmentCanadaConnector environmentCanadaConnector;
    private final WeatherNetworkConnector weatherNetworkConnector;

    public Coordinator()
    {
        environmentCanadaConnector = new EnvironmentCanadaConnector();
        weatherNetworkConnector = new WeatherNetworkConnector();
    }
}
