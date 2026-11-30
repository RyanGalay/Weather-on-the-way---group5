import java.io.*;
import java.util.Scanner;
import java.util.ArrayList;

/**
 * Method to load trip information from file
 *
 * @author Nate Hanson
 * @version Sunday Nov. 29, 2026
 */
public class loadTrip
{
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
}