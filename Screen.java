

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/**
 * Write a description of JavaFX class Screen here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Screen extends Application
{
    private Stage stage;
    private Label tripDisplay;
    
    public static void main(String[] args)
    {
        launch(args);
    }

    /**
     * The start method is the main entry point for every JavaFX application. 
     * It is called after the init() method has returned and after 
     * the system is ready for the application to begin running.
     *
     * @param  stage the primary stage for this application.
     */
    @Override
    public void start(Stage primaryStage)
    {
        stage = primaryStage;
        stage.setTitle("Weather-On-The-Way");
        
        showMainScreen();
        
        stage.show();
    }
    
    public void showMainScreen()
    {
        Label title = new Label("Weather-On-The-Way");
        title.setStyle("-fx-font-size: 24px;");
        
        tripDisplay = new Label("No trip selected");
    }
}