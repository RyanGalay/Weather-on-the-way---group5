import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UIsimple extends Application {

    private enum ScreenView {
        SAVED_TRIPS,
        CREATE_TRIP,
        TRIP_PLANNER
    }

    private final Coordinator coordinator = Init.initialize();
    private final ObservableList<String> savedTripNames = FXCollections.observableArrayList();
    private final ObservableList<String> routeItems = FXCollections.observableArrayList();

    private BorderPane rootPane;
    private VBox savedTripsScreen;
    private VBox createTripScreen;
    private VBox tripPlannerScreen;

    private Label activeTripLabel;
    private ListView<String> routeListView;
    private TextArea outputArea;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Weather on the Way");

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(165);
        outputArea.setWrapText(true);

        savedTripsScreen = createSavedTripsScreen();
        createTripScreen = createNewTripScreen();
        tripPlannerScreen = createTripPlannerScreen();

        rootPane = new BorderPane();
        rootPane.setTop(createNavBar());
        rootPane.setBottom(createOutputSection());

        refreshSavedTrips();
        switchScreen(ScreenView.SAVED_TRIPS);

        stage.setScene(new Scene(rootPane, 900, 660));
        stage.show();
    }

    private HBox createNavBar() {
        Button savedTripsBtn = new Button("Saved Trips");
        Button createTripBtn = new Button("Create New Trip");
        Button plannerBtn = new Button("Trip Planner");

        savedTripsBtn.setOnAction(e -> {
            refreshSavedTrips();
            switchScreen(ScreenView.SAVED_TRIPS);
        });
        createTripBtn.setOnAction(e -> switchScreen(ScreenView.CREATE_TRIP));
        plannerBtn.setOnAction(e -> {
            refreshRouteList();
            switchScreen(ScreenView.TRIP_PLANNER);
        });

        HBox bar = new HBox(10, savedTripsBtn, createTripBtn, plannerBtn);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color: #f2f4f7; -fx-border-color: #d0d7de; -fx-border-width: 0 0 1 0;");
        return bar;
    }

    private VBox createOutputSection() {
        Label title = new Label("Status / Weather Plan");
        title.setStyle("-fx-font-weight: bold;");

        VBox box = new VBox(6, title, outputArea);
        box.setPadding(new Insets(0, 16, 16, 16));
        return box;
    }

    private void switchScreen(ScreenView view) {
        switch (view) {
            case SAVED_TRIPS -> rootPane.setCenter(savedTripsScreen);
            case CREATE_TRIP -> rootPane.setCenter(createTripScreen);
            case TRIP_PLANNER -> {
                updateActiveTripLabel();
                refreshRouteList();
                rootPane.setCenter(tripPlannerScreen);
            }
        }
    }

    // --- Screen 1: Saved Trips ---
    private VBox createSavedTripsScreen() {
        Label heading = new Label("Saved Trips");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ListView<String> savedList = new ListView<>(savedTripNames);
        savedList.setPrefHeight(240);

        Button openBtn = new Button("Open Selected Trip");
        Button refreshBtn = new Button("Refresh");
        Button newTripBtn = new Button("Create New Trip");

        openBtn.setOnAction(e -> {
            String selected = savedList.getSelectionModel().getSelectedItem();
            if (selected == null || selected.isBlank()) {
                outputArea.setText("Select a trip from the list to open it.");
                return;
            }
            coordinator.loadTrip(selected);
            if (coordinator.trip == null) {
                outputArea.setText("Could not load trip \"" + selected + "\".");
                return;
            }
            outputArea.setText("Loaded trip: " + coordinator.trip.name);
            switchScreen(ScreenView.TRIP_PLANNER);
        });

        refreshBtn.setOnAction(e -> {
            refreshSavedTrips();
            outputArea.setText("Refreshed saved trips (" + savedTripNames.size() + " found).");
        });

        newTripBtn.setOnAction(e -> switchScreen(ScreenView.CREATE_TRIP));

        HBox actions = new HBox(10, openBtn, refreshBtn, newTripBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox screen = new VBox(12, heading, savedList, actions);
        screen.setPadding(new Insets(16));
        return screen;
    }

    // --- Screen 2: Create New Trip ---
    private VBox createNewTripScreen() {
        Label heading = new Label("Create a New Trip");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField tripNameField = new TextField();
        tripNameField.setPromptText("Trip name (e.g., Maritime Trip)");
        tripNameField.setPrefWidth(260);

        TextField originField = new TextField("Saint John");
        originField.setPromptText("Starting city (e.g., Saint John)");
        originField.setPrefWidth(220);

        Button createAndGoBtn = new Button("Create Trip & Open Planner");
        Button backBtn = new Button("Back to Saved Trips");

        createAndGoBtn.setOnAction(e -> {
            String origin = originField.getText().trim();
            if (origin.isEmpty()) {
                outputArea.setText("Please enter a starting city.");
                return;
            }

            String enteredName = tripNameField.getText().trim();
            String tripName = enteredName.isEmpty() ? (origin + " Trip") : enteredName;

            try {
                if (!coordinator.isCityAvailable(origin)) {
                    outputArea.setText("Environment Canada could not find the city: " + origin);
                    return;
                }
                coordinator.startTrip(tripName);
                if (!coordinator.addOrigin(origin)) {
                    outputArea.setText("Could not add starting city: " + origin);
                    return;
                }
                tripNameField.clear();
                outputArea.setText("Created trip \"" + tripName + "\" starting in " + origin + ".");
                switchScreen(ScreenView.TRIP_PLANNER);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                outputArea.setText("Could not create trip: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> {
            refreshSavedTrips();
            switchScreen(ScreenView.SAVED_TRIPS);
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Trip Name:"), 0, 0);
        form.add(tripNameField, 1, 0);
        form.add(new Label("Origin City:"), 0, 1);
        form.add(originField, 1, 1);

        HBox buttons = new HBox(10, createAndGoBtn, backBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox screen = new VBox(14, heading, form, buttons);
        screen.setPadding(new Insets(16));
        return screen;
    }

    // --- Screen 3: Using / Planning a Trip ---
    private VBox createTripPlannerScreen() {
        activeTripLabel = new Label("Active Trip: None");
        activeTripLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button saveBtn = new Button("Save Trip");
        saveBtn.setOnAction(e -> {
            if (coordinator.trip == null) {
                outputArea.setText("No active trip to save.");
                return;
            }
            coordinator.saveTrip();
            refreshSavedTrips();
            outputArea.setText("Saved trip \"" + coordinator.trip.name + "\" to Save.txt.");
        });

        HBox topRow = new HBox(15, activeTripLabel, saveBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Add city along route (hours converted to minutes internally)
        TextField cityField = new TextField();
        cityField.setPromptText("Next city (e.g., Moncton)");
        cityField.setPrefWidth(180);

        TextField hoursField = new TextField();
        hoursField.setPromptText("Hours (e.g., 1.5)");
        hoursField.setPrefWidth(120);

        Button addCityBtn = new Button("Add City");
        addCityBtn.setOnAction(e -> {
            if (coordinator.trip == null) {
                outputArea.setText("Create or load a trip first.");
                return;
            }
            String cityName = cityField.getText().trim();
            if (cityName.isEmpty()) {
                outputArea.setText("Enter a city name.");
                return;
            }
            try {
                double hours = Double.parseDouble(hoursField.getText().trim());
                if (!Double.isFinite(hours) || hours <= 0) {
                    throw new NumberFormatException();
                }
                int travelMinutes = (int) Math.round(hours * 60.0);
                if (!coordinator.addCity(cityName, travelMinutes, 0)) {
                    outputArea.setText("Environment Canada could not find the city: " + cityName);
                    return;
                }
                cityField.clear();
                hoursField.clear();
                refreshRouteList();
                outputArea.setText("Added " + cityName + " (" + hours + " hrs = " + travelMinutes + " mins).");
            } catch (NumberFormatException ex) {
                outputArea.setText("Enter a valid positive number of hours (e.g., 1.5 or 2.5).");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                outputArea.setText("Could not add city: " + ex.getMessage());
            }
        });

        HBox addCityRow = new HBox(10,
                new Label("City:"), cityField,
                new Label("Hours From Prev:"), hoursField,
                addCityBtn
        );
        addCityRow.setAlignment(Pos.CENTER_LEFT);

        // Route list + stop controls
        routeListView = new ListView<>(routeItems);
        routeListView.setPrefHeight(160);

        TextField stopMinsField = new TextField("20");
        stopMinsField.setPrefWidth(70);

        Button setStopBtn = new Button("Set Stop");
        Button removeStopBtn = new Button("Remove Stop");

        setStopBtn.setOnAction(e -> {
            int idx = routeListView.getSelectionModel().getSelectedIndex();
            if (coordinator.trip == null || idx <= 0 || idx >= coordinator.trip.cities.size()) {
                outputArea.setText("Select a city after the origin first.");
                return;
            }
            try {
                int mins = Integer.parseInt(stopMinsField.getText().trim());
                if (mins < 0) throw new NumberFormatException();
                coordinator.addStop(idx, mins);
                refreshRouteList();
                outputArea.setText("Set " + coordinator.trip.cities.get(idx).name + " as a " + mins + "-minute stop.");
            } catch (NumberFormatException ex) {
                outputArea.setText("Enter a valid non-negative integer for stop minutes.");
            }
        });

        removeStopBtn.setOnAction(e -> {
            int idx = routeListView.getSelectionModel().getSelectedIndex();
            if (coordinator.trip == null || idx <= 0 || idx >= coordinator.trip.cities.size()) {
                outputArea.setText("Select a city after the origin first.");
                return;
            }
            City target = coordinator.trip.cities.get(idx);
            target.removeStop();
            refreshRouteList();
            outputArea.setText("Removed stop from " + target.name + ".");
        });

        HBox stopRow = new HBox(10,
                new Label("Stop Minutes:"), stopMinsField,
                setStopBtn, removeStopBtn
        );
        stopRow.setAlignment(Pos.CENTER_LEFT);

        // Date, start time, and forecast request
        DatePicker datePicker = new DatePicker(LocalDate.of(2026, 12, 15));
        TextField timeField = new TextField("9:00am");
        timeField.setPrefWidth(95);

        Button forecastBtn = new Button("Get Weather Plan");
        forecastBtn.setOnAction(e -> {
            if (coordinator.trip == null || coordinator.trip.cities == null || coordinator.trip.cities.size() < 2) {
                outputArea.setText("Add an origin and at least one city before requesting a forecast.");
                return;
            }
            LocalDate date = datePicker.getValue();
            LocalTime time = parseStartTime(timeField.getText());
            if (date == null || time == null) {
                outputArea.setText("Enter a valid date and start time (e.g., 9:00am).");
                return;
            }
            try {
                String planText = coordinator.requestForecast(LocalDateTime.of(date, time));
                outputArea.setText(planText);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                outputArea.setText(ex.getMessage());
            }
        });

        HBox forecastRow = new HBox(10,
                new Label("Date:"), datePicker,
                new Label("Start Time:"), timeField,
                forecastBtn
        );
        forecastRow.setAlignment(Pos.CENTER_LEFT);

        VBox screen = new VBox(12,
                topRow,
                new Separator(),
                addCityRow,
                routeListView,
                stopRow,
                new Separator(),
                forecastRow
        );
        screen.setPadding(new Insets(16));
        return screen;
    }

    private void updateActiveTripLabel() {
        if (coordinator.trip == null) {
            activeTripLabel.setText("Active Trip: None");
        } else {
            activeTripLabel.setText("Active Trip: " + coordinator.trip.name);
        }
    }

    private void refreshRouteList() {
        if (routeListView == null) return;
        int selected = routeListView.getSelectionModel().getSelectedIndex();
        routeItems.clear();

        if (coordinator.trip == null || coordinator.trip.cities == null) {
            return;
        }

        List<City> cities = coordinator.trip.cities;
        int lastIdx = cities.size() - 1;
        for (int i = 0; i < cities.size(); i++) {
            City c = cities.get(i);
            String role = (i == 0) ? "Origin" : (i == lastIdx ? "Current End" : "Route City");
            String stopDesc = (i == 0) ? "" : (c.stop ? " [Stop: " + c.stopLength + " min]" : " [No Stop]");
            routeItems.add(c.name + " (" + role + ")" + stopDesc);
        }

        if (selected >= 0 && selected < routeItems.size()) {
            routeListView.getSelectionModel().select(selected);
        }
    }

    private void refreshSavedTrips() {
        savedTripNames.clear();
        try {
            ArrayList<Trip> trips = Trip.loadTrip();
            if (trips != null) {
                for (Trip t : trips) {
                    if (t != null && t.name != null && !t.name.isBlank()) {
                        savedTripNames.add(t.name);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private LocalTime parseStartTime(String raw) {
        if (raw == null) return null;
        String normalized = raw.trim().toUpperCase(Locale.ENGLISH).replaceAll("\\s+", "");
        for (String fmt : new String[]{"h:mma", "ha", "H:mm", "HH:mm"}) {
            try {
                return LocalTime.parse(normalized, DateTimeFormatter.ofPattern(fmt, Locale.ENGLISH));
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    public static void main(String[] args) {
        launch(args);
    }
}