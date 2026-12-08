
/****************************************
 * tripSegment object and related methods
 *
 * Nov 27 2026
 *
 * Ryan Galay
 ****************************************/

public class tripSegment
{
    City city1;
    City city2;
    double interval = 0;
    // constructor
    public tripSegment(City city1, City city2)
    {
        this.city1 = city1;
        this.city2 = city2;
    }

    // set a time interval (may be temporary)
    public void setInterval(double interval)
    {
        this.interval = interval;
    }

    public String toString()
    {
        return "&tripSegment:\n"+city1.toString()+""+city2.toString()+""+interval+"\n!\n";
    }
}
