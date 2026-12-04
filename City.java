
/****************************************
* city object and related methods
* 
* Nov 27 2026
* 
* Ryan Galay
****************************************/

public class City
{
	String name;
	int timezone;
	boolean stop;
	int stopLength;
	int arrivalTime;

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

	public int getArrivalTime()
	{
		return arrivalTime;
	}

	// change the arrival time of the city
	public void setArrivalTime(int arrivalTime)
	{
		this.arrivalTime = arrivalTime;
	}

	public String toString()
	{
		return "+City\n"+ name +"\n"+ timezone+"\n-\n";
	}
}