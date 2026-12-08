import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.FileChooser;

import java.time.LocalDateTime;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.io.File;


public class UI extends Application 
{

    private final Coordinator coordinator = Init.initialize();
    private final ObservableList<String> routeItems = FXCollections.observableArrayList();
    private Trip currentTrip;

    @Override
    public void start(Stage stage) 
    {
        stage.setTitle("Weather on the Way");

        // 1. Origin / Trip creation
        TextField originField = new TextField("Saint John");
        Button createTripBtn = new Button("Create Trip");
        Label tripStatusLabel = new Label("Trip: None");

        HBox originRow = new HBox(10,
                new Label("Origin:"), originField, createTripBtn, tripStatusLabel
        );
        originRow.setAlignment(Pos.CENTER_LEFT);

        // 2. Add city (no stop by default) + travel hours (converted to minutes internally)
        TextField cityField = new TextField();
        cityField.setPromptText("City (e.g., Moncton)");
        TextField hoursField = new TextField();
        hoursField.setPromptText("Hours (e.g., 1.5)");
        hoursField.setPrefWidth(135);

        Button addCityBtn = new Button("Add City (No Stop)");

        HBox addCityRow = new HBox(10,
                new Label("City:"), cityField,
                new Label("Hours From Prev:"), hoursField,
                addCityBtn
        );
        addCityRow.setAlignment(Pos.CENTER_LEFT);

        // 3. Route list + convert selected city to/from a stop
        ListView<String> routeListView = new ListView<>(routeItems);
        routeListView.setPrefHeight(165);

        TextField stopMinsField = new TextField("20");
        stopMinsField.setPrefWidth(70);
        Button makeStopBtn = new Button("Make Selected City a Stop");
        Button clearStopBtn = new Button("Remove Stop");

        HBox stopRow = new HBox(10,
                new Label("Stop Duration (min):"), stopMinsField, makeStopBtn, clearStopBtn
        );
        stopRow.setAlignment(Pos.CENTER_LEFT);

        // 4. Start date/time + request weather plan
        DatePicker datePicker = new DatePicker(LocalDate.of(2026, 12, 15));
        TextField startTimeField = new TextField("9:00am");
        startTimeField.setPrefWidth(95);
        Button getPlanBtn = new Button("Get Weather Plan");

        HBox scheduleRow = new HBox(10,
                new Label("Date:"), datePicker,
                new Label("Start Time (UTC):"), startTimeField,
                getPlanBtn
        );
        scheduleRow.setAlignment(Pos.CENTER_LEFT);

        // 5. Output area
        TextArea outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(165);

        // Provide a file name and button for saving the current trip.
        TextField saveFileField = new TextField();
        saveFileField.setPromptText("File name (e.g., my-trip)");

        Button saveTripButton = new Button("Save Trip");
        Button loadTripButton = new Button("Load Trip");

        HBox saveRow = new HBox(
            10, new Label("File name:"), saveFileField, saveTripButton, loadTripButton
        );
        saveRow.setAlignment(Pos.CENTER_LEFT);

        // Let the user select a saved file and display its trip.
        loadTripButton.setOnAction(e -> 
        {
            // Open the file chooser for a text file.
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Load Trip");
            chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text files", "*.txt")
            );

            File selectedFile = chooser.showOpenDialog(stage);

            // Leave the current trip as it is when selection is cancelled.
            if (selectedFile == null)
            {
                return;
            }

            try
            {
                // Load the file and make its trip available to the UI.
                coordinator.loadTrip(selectedFile);
                currentTrip = coordinator.trip;

                // Refresh the route and trip name shown on screen.
                refreshRouteList(routeListView);
                tripStatusLabel.setText("Trip: " + currentTrip.name);
                outputArea.setText(
                    "Loaded trip from " + selectedFile.getName() + "."
                );
            }
            catch (IOException | SecurityException ex)
            {
                // Display the error while retaining the current trip.
                outputArea.setText("Could not load the trip: " + ex.getMessage());
            }
        });

        // Save the trip under a new name and show the result.
        saveTripButton.setOnAction(e -> {
            // Require a trip and a file name.
            if (currentTrip == null)
            {
                outputArea.setText("Create a trip before saving.");
                return;
            }

            String fileName = saveFileField.getText().trim();

            if (fileName.isEmpty())
            {
                outputArea.setText("Enter a file name for the trip.");
                return;
            }

            // Add the text-file extension when it was not entered.
            if (!fileName.toLowerCase(Locale.ROOT).endsWith(".txt"))
            {
                fileName += ".txt";
            }

            try
            {
                // Save the trip and confirm the selected name.
                coordinator.saveTrip(fileName);
                outputArea.setText("Trip saved to " + fileName + ".");
            }
            catch (FileAlreadyExistsException ex)
            {
                // Ask for a different name when the file already exists.
                outputArea.setText(
                    "A file with that name already exists. Choose another name."
                );
            }
            catch (IOException | IllegalArgumentException | IllegalStateException ex)
            {
                // Show the reason the trip could not be saved.
                outputArea.setText("Could not save the trip: " + ex.getMessage());
            }
        });

        createTripBtn.setOnAction(e -> 
        {
            String origin = originField.getText().trim();

            if (origin.isEmpty()) 
            {
                outputArea.setText("Enter a starting city.");
                return;
            }

            // Check the origin before replacing the current trip.
            try
            {
                if (!coordinator.isCityAvailable(origin))
                {
                    outputArea.setText(
                        "Environment Canada could not find the city: " + origin
                    );
                    return;
                }
            }
            catch (IllegalStateException ex)
            {
                // Show a service error while keeping the current trip.
                outputArea.setText("Could not validate the city: " + ex.getMessage());
                return;
            }

            coordinator.startTrip(origin + " Trip");
            currentTrip = coordinator.trip;
            currentTrip.addOrigin(origin);

            refreshRouteList(routeListView);

            tripStatusLabel.setText("Trip: " + currentTrip.name);
            outputArea.setText("Created trip starting in " + origin + ".");
        });

        addCityBtn.setOnAction(e -> 
        {
            if (currentTrip == null) 
            {
                outputArea.setText("Click 'Create Trip' first.");
                return;
            }

            String cityName = cityField.getText().trim();

            if (cityName.isEmpty()) 
            {
                outputArea.setText("Enter a city name.");
                return;
            }

            try 
            {
                double hours = Double.parseDouble(hoursField.getText().trim());

                if (hours <= 0 || !Double.isFinite(hours)) 
                {
                    throw new NumberFormatException();
                }
                
                int travelMins = (int) Math.round(hours * 60.0);

                // Check the city through the coordinator before adding it.
                if (!coordinator.addCity(cityName, travelMins, 0))
                {
                    outputArea.setText(
                        "Environment Canada could not find the city: " + cityName
                    );
                    return;
                }

                cityField.clear();
                hoursField.clear();

                refreshRouteList(routeListView);

                outputArea.setText("Added " + cityName + " (" + hours + " hrs = " + travelMins + " mins, no stop).");
            } 
            catch (NumberFormatException ex) 
            {
                outputArea.setText("Enter a valid positive number of hours (e.g., 1.5 or 2.5).");
            }
            catch (IllegalStateException ex)
            {
                // Show a connection or service error without adding the city.
                outputArea.setText("Could not validate the city: " + ex.getMessage());
            }
        });

        makeStopBtn.setOnAction(e -> 
        {
            int idx = routeListView.getSelectionModel().getSelectedIndex();
            
            if (currentTrip == null || idx <= 0 || idx >= currentTrip.cities.size()) 
            {
                outputArea.setText("Select a route city (other than the origin) first.");
                return;
            }
            try 
            {
                int mins = Integer.parseInt(stopMinsField.getText().trim());
                if (mins < 0) throw new NumberFormatException();
                City target = currentTrip.cities.get(idx);
                target.setStop(mins);
                refreshRouteList(routeListView);
                outputArea.setText("Set " + target.name + " as a " + mins + "-minute stop.");
            } 
            catch (NumberFormatException ex) 
            {
                outputArea.setText("Enter a valid non-negative integer for stop minutes.");
            }
        });

        clearStopBtn.setOnAction(e -> 
        {
            int idx = routeListView.getSelectionModel().getSelectedIndex();

            if (currentTrip == null || idx <= 0 || idx >= currentTrip.cities.size()) 
            {
                outputArea.setText("Select a route city first.");
                return;
            }

            City target = currentTrip.cities.get(idx);
            target.removeStop();

            refreshRouteList(routeListView);
            outputArea.setText("Removed stop from " + target.name + ".");
        });

        getPlanBtn.setOnAction(e -> 
        {
            if (currentTrip == null || currentTrip.cities.size() < 2) 
            {
                outputArea.setText("Create a trip and add at least one city first.");
                return;
            }

            LocalDate date = datePicker.getValue();
            LocalTime time = parseStartTime(startTimeField.getText());

            if (date == null || time == null) 
            {
                outputArea.setText("Enter a valid date and start time (e.g., 9:00am).");
                return;
            }

            // Combine the selected date and time for the UTC forecast request.
            LocalDateTime startTime = LocalDateTime.of(date, time);

            try
            {
                // Request the trip forecast and display the returned plan.
                String planText = coordinator.requestForecast(startTime);
                outputArea.setText(planText);
            }
            catch (IllegalArgumentException | IllegalStateException ex)
            {
                // Display a forecast or connection error to the user.
                outputArea.setText(ex.getMessage());
            }
        });

        VBox root = new VBox(12,
                originRow, new Separator(),
                addCityRow, routeListView, stopRow, new Separator(),
                scheduleRow, saveRow, outputArea
        );
        root.setPadding(new Insets(16));

        stage.setScene(new Scene(root, 840, 610));
        stage.show();

    }

    private void refreshRouteList(ListView<String> listView) 
    {
        if (currentTrip == null) 
        {
            routeItems.clear();
            return;
        }
        
        int selected = (listView != null) ? listView.getSelectionModel().getSelectedIndex() : -1;
        routeItems.clear();
        int lastIndex = currentTrip.cities.size() - 1;

        for (int i = 0; i < currentTrip.cities.size(); i++) 
        {
            City c = currentTrip.cities.get(i);
            String role = (i == 0) ? "Origin" : (i == lastIndex ? "Current End" : "Route City");
            String stopInfo = c.stop ? " [Stop: " + c.stopLength + " min]" : " [No Stop]";
            routeItems.add(c.name + " (" + role + ")" + (i == 0 ? "" : stopInfo));
        }

        if (listView != null && selected >= 0 && selected < routeItems.size()) 
        {
            listView.getSelectionModel().select(selected);
        }
    }

    private LocalTime parseStartTime(String raw) 
    {
        if (raw == null) return null;

        String normalized = raw.trim().toUpperCase(Locale.ENGLISH).replaceAll("\\s+", "");

        for (String fmt : new String[]{"h:mma", "ha", "H:mm", "HH:mm"}) 
        {
            try 
            {
                return LocalTime.parse(normalized, DateTimeFormatter.ofPattern(fmt, Locale.ENGLISH));
            } 
            catch (DateTimeParseException ignored) 
            {}
        }
        return null;
    }

    public static void main(String[] args) 
    {
        launch(args);
    }
}