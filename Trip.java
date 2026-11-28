import java.util.ArrayList;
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
    int startTime;
    double variability;

    // constructor
    public Trip()
    {
        segments = new ArrayList<>();
        cities = new ArrayList<>();
        plan = new weatherPlan();
    }

    // set start time when ready
    public void setStartTime(int startTime)
    {
        this.startTime = startTime;
    }

    // set variability
    public void setVariability(double variability)
    {
        this.variability = variability;
    }
}