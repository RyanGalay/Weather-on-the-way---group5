import java.time.LocalDateTime;

/****************************************
* city object and related methods
* 
 * @uthor Ryan Galay, Anyanwu Benedict Chukwuemeka
 * @version Dec 7, 2026
****************************************/

public class City
{
	String name;
	double timezone;
	boolean stop;
	int stopLength;
	double arrivalTime;
    private LocalDateTime forecastArrivalTime;

	// city constructor
	public City(String name, int timezone)
	{
		this.name = name;
		this.timezone = timezone;
		this.stopLength = 0;
	}

	// method to convert a city to a stop
	public void setStop(int stopLength)
	{
		this.stop = true;
		this.stopLength = stopLength;
	}

	// method to convert a stop back into a city
	public void removeStop()
	{
		this.stop = false;
		this.stopLength = 0;
	}

	public double getArrivalTime()
	{
		return arrivalTime;
	}

	// change the arrival time of the city
	public void setArrivalTime(double arrivalTime)
	{
		this.arrivalTime = arrivalTime;
	}

    // Return the arrival date and time used to retrieve the forecast.
    public LocalDateTime getForecastArrivalTime()
    {
        return forecastArrivalTime;
    }

    // Store the calculated arrival date and time.
    public void setForecastArrivalTime(LocalDateTime arrivalTime)
    {
        this.forecastArrivalTime = arrivalTime;
    }

	public String toString()
	{
		return "+City\n"+ name +"\n"+ timezone+"\n-\n";
	}
}
