

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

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
        
        Button saveButton = new Button("Save Trip");
        Button loadButton = new Button("Load Trip");
        Button createButton = new Button("Create Trip");
        Button editButton = new Button("Edit Trip");
        
        saveButton.setOnAction(e -> saveTrip());
        loadButton.setOnAction(e -> loadTrip());
        createButton.setOnAction(e -> createTrip());
        editButton.setOnAction(e -> editTrip());
        
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(saveButton, loadButton, createButton,
            editButton);
        buttons.setAlignment(Pos.CENTER);
        
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(title, tripDisplay, buttons);
        
        Scene scene = new Scene(layout, 700, 400);
        stage.setScene(scene);
        
    }
    
    public void saveTrip()
    {
        
    }
    
    public void loadTrip()
    {
        
    }
    
    public void createTrip()
    {
        
    }
    
    public void editTrip()
    {
        
    }
}