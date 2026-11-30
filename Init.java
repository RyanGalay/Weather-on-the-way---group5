/*********************************************
 * Initialization class - Initializes the application 
 * and connects to the weather network.
 * 
 * @author Anyanwu Benedict Chukwuemeka
 * @version Nov 29, 2026
 ********************************************/

public final class Init 
{
    private Init()
    {}

    // Create the coordinator and return it to the UI.
    public static Coordinator initialize()
    {
        return new Coordinator();
    }
}
