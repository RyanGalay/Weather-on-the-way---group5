import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UI extends Application {

    private enum ScreenView {
        SAVED_TRIPS,
        CREATE_TRIP,
        TRIP_PLANNER
    }

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #e2e8f0; " +
                    "-fx-border-radius: 10; " +
                    "-fx-border-width: 1;";

    private static final String PRIMARY_BTN_STYLE =
            "-fx-background-color: #2563eb; " +
                    "-fx-text-fill: #ffffff; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 6; " +
                    "-fx-padding: 8 14;";

    private static final String SECONDARY_BTN_STYLE =
            "-fx-background-color: #f1f5f9; " +
                    "-fx-text-fill: #0f172a; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 6; " +
                    "-fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 6; " +
                    "-fx-padding: 8 14;";

    private static final String TRIP_TILE_STYLE =
            "-fx-background-color: #f8fafc; " +
                    "-fx-text-fill: #0f172a; " +
                    "-fx-font-size: 14px; " +
                    "-fx-font-weight: bold; " +
                    "-fx-alignment: CENTER_LEFT; " +
                    "-fx-background-radius: 8; " +
                    "-fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 8; " +
                    "-fx-padding: 12 16;";

    private final Coordinator coordinator = Init.initialize();
    private final List<Trip> loadedTrips = new ArrayList<>();
    private final Map<String, weatherPlan.ForecastEntry> weatherByCity = new HashMap<>();

    private BorderPane rootPane;
    private VBox savedTripsScreen;
    private VBox createTripScreen;
    private VBox tripPlannerScreen;

    private VBox tripButtonsContainer;
    private VBox routeGraphContainer;
    private Label activeTripLabel;

    private ToggleButton toggleSummaryBtn;
    private VBox summaryCard;
    private TextArea outputArea;
    private int selectedCityIndex = -1;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Weather on the Way");

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(115);
        outputArea.setWrapText(true);
        outputArea.setStyle(
                "-fx-font-family: 'Segoe UI', 'Inter', 'Arial', sans-serif; " +
                        "-fx-font-size: 13px; " +
                        "-fx-control-inner-background: #f8fafc; " +
                        "-fx-background-radius: 8;"
        );

        savedTripsScreen = createSavedTripsScreen();
        createTripScreen = createNewTripScreen();
        tripPlannerScreen = createTripPlannerScreen();

        rootPane = new BorderPane();
        rootPane.setStyle("-fx-background-color: #f8fafc;");
        rootPane.setBottom(createBottomBar());

        refreshSavedTrips();
        switchScreen(ScreenView.SAVED_TRIPS);

        Scene scene = new Scene(rootPane, 940, 740);
        scene.getRoot().setStyle("-fx-font-family: 'Segoe UI', 'Inter', 'Arial', sans-serif;");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createBottomBar() {
        Label title = new Label("Status & Forecast Summary");
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");

        toggleSummaryBtn = new ToggleButton("Show Summary");
        toggleSummaryBtn.setStyle(SECONDARY_BTN_STYLE);
        toggleSummaryBtn.setSelected(false);
        toggleSummaryBtn.setOnAction(e -> {
            boolean showing = toggleSummaryBtn.isSelected();
            toggleSummaryBtn.setText(showing ? "Hide Summary" : "Show Summary");
            setSummaryVisible(showing);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerRow = new HBox(10, title, spacer, toggleSummaryBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        summaryCard = new VBox(8, headerRow, outputArea);
        summaryCard.setPadding(new Insets(10, 14, 10, 14));
        summaryCard.setStyle(CARD_STYLE);

        outputArea.setVisible(false);
        outputArea.setManaged(false);

        VBox wrapper = new VBox(summaryCard);
        wrapper.setPadding(new Insets(0, 20, 18, 20));
        return wrapper;
    }

    private void setSummaryVisible(boolean visible) {
        outputArea.setVisible(visible);
        outputArea.setManaged(visible);
        if (toggleSummaryBtn != null && toggleSummaryBtn.isSelected() != visible) {
            toggleSummaryBtn.setSelected(visible);
            toggleSummaryBtn.setText(visible ? "Hide Summary" : "Show Summary");
        }
    }

    private void postSummary(String message) {
        outputArea.setText(message);
        setSummaryVisible(true);
    }

    private void switchScreen(ScreenView view) {
        switch (view) {
            case SAVED_TRIPS -> rootPane.setCenter(savedTripsScreen);
            case CREATE_TRIP -> rootPane.setCenter(createTripScreen);
            case TRIP_PLANNER -> {
                selectedCityIndex = -1;
                updateActiveTripLabel();
                refreshRouteGraph();
                rootPane.setCenter(tripPlannerScreen);
            }
        }
    }

    // --- Main Screen (Hub): Saved Trips as Buttons ---
    private VBox createSavedTripsScreen() {
        Label heading = new Label("Saved Trips");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label subtitle = new Label("Click a saved trip button to open it, or create a new trip.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        VBox header = new VBox(2, heading, subtitle);

        tripButtonsContainer = new VBox(10);
        tripButtonsContainer.setPadding(new Insets(4));

        ScrollPane tripScroll = new ScrollPane(tripButtonsContainer);
        tripScroll.setFitToWidth(true);
        tripScroll.setPrefHeight(280);
        tripScroll.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-background: transparent; " +
                        "-fx-border-color: #e2e8f0; " +
                        "-fx-border-radius: 8;"
        );

        Button newTripBtn = new Button("+ Create New Trip");
        newTripBtn.setStyle(PRIMARY_BTN_STYLE);
        newTripBtn.setOnAction(e -> switchScreen(ScreenView.CREATE_TRIP));

        Button refreshBtn = new Button("Refresh Trips");
        refreshBtn.setStyle(SECONDARY_BTN_STYLE);
        refreshBtn.setOnAction(e -> {
            refreshSavedTrips();
            postSummary("Refreshed saved trips (" + loadedTrips.size() + " found).");
        });

        HBox bottomActions = new HBox(10, newTripBtn, refreshBtn);
        bottomActions.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, header, tripScroll, bottomActions);
        card.setPadding(new Insets(20));
        card.setStyle(CARD_STYLE);

        VBox screen = new VBox(card);
        screen.setPadding(new Insets(20, 20, 12, 20));
        return screen;
    }

    private void rebuildSavedTripButtons() {
        tripButtonsContainer.getChildren().clear();

        if (loadedTrips.isEmpty()) {
            Label emptyLbl = new Label("No saved trips found in Save.txt yet. Click \"Create New Trip\" to start one.");
            emptyLbl.setStyle("-fx-text-fill: #64748b; -fx-padding: 12;");
            tripButtonsContainer.getChildren().add(emptyLbl);
            return;
        }

        for (Trip t : loadedTrips) {
            if (t == null || t.name == null || t.name.isBlank()) {
                continue;
            }
            int legCount = (t.cities == null) ? 0 : Math.max(0, t.cities.size() - 1);
            String routePreview = formatRoutePreview(t);
            Button tripBtn = new Button(t.name + "   •   " + legCount + " leg(s)" + routePreview);
            tripBtn.setMaxWidth(Double.MAX_VALUE);
            tripBtn.setStyle(TRIP_TILE_STYLE);

            tripBtn.setOnAction(e -> {
                coordinator.loadTrip(t.name);
                if (coordinator.trip == null) {
                    postSummary("Could not load trip \"" + t.name + "\".");
                    return;
                }
                weatherByCity.clear();
                postSummary("Loaded trip: " + coordinator.trip.name);
                switchScreen(ScreenView.TRIP_PLANNER);
            });

            tripButtonsContainer.getChildren().add(tripBtn);
        }
    }

    private String formatRoutePreview(Trip t) {
        if (t.cities == null || t.cities.isEmpty()) {
            return "";
        }
        List<String> names = new ArrayList<>();
        for (City c : t.cities) {
            if (c != null && c.name != null && !c.name.isBlank()) {
                names.add(c.name);
            }
        }
        return names.isEmpty() ? "" : "   (" + String.join(" → ", names) + ")";
    }

    // --- Sub-Screen A (Accessed from Main Screen): Create New Trip ---
    private VBox createNewTripScreen() {
        Button backBtn = new Button("← Back to Saved Trips");
        backBtn.setStyle(SECONDARY_BTN_STYLE);
        backBtn.setOnAction(e -> {
            refreshSavedTrips();
            switchScreen(ScreenView.SAVED_TRIPS);
        });

        Label heading = new Label("Create a New Trip");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label subtitle = new Label("Enter a unique trip name and starting city to open it in the planner (not saved to file until you save).");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        VBox titleBlock = new VBox(2, heading, subtitle);

        TextField tripNameField = new TextField();
        tripNameField.setPromptText("e.g., Maritime Trip");
        tripNameField.setPrefWidth(280);

        TextField originField = new TextField("Saint John");
        originField.setPromptText("e.g., Saint John");
        originField.setPrefWidth(240);

        Label nameLbl = new Label("Trip Name");
        nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        Label originLbl = new Label("Starting City");
        originLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(12);
        form.add(nameLbl, 0, 0);
        form.add(tripNameField, 1, 0);
        form.add(originLbl, 0, 1);
        form.add(originField, 1, 1);

        Button createBtn = new Button("Create & Open Trip");
        createBtn.setStyle(PRIMARY_BTN_STYLE);

        createBtn.setOnAction(e -> {
            String tripName = tripNameField.getText().trim();
            if (tripName.isEmpty()) {
                postSummary("Please enter a name for the trip.");
                return;
            }

            refreshSavedTrips();
            if (isSavedTripName(tripName)) {
                postSummary("A saved trip named \"" + tripName + "\" already exists. Please choose a different name.");
                return;
            }

            String origin = originField.getText().trim();
            if (origin.isEmpty()) {
                postSummary("Please enter a starting city.");
                return;
            }

            try {
                if (!coordinator.isCityAvailable(origin)) {
                    postSummary("Environment Canada could not find the city: " + origin);
                    return;
                }
                coordinator.startTrip(tripName);
                if (!coordinator.addOrigin(origin)) {
                    postSummary("Could not add starting city: " + origin);
                    return;
                }
                weatherByCity.clear();
                tripNameField.clear();
                postSummary("Opened trip \"" + tripName + "\" starting in " + origin + " (unsaved).");
                switchScreen(ScreenView.TRIP_PLANNER);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                postSummary("Could not create trip: " + ex.getMessage());
            }
        });

        HBox actionRow = new HBox(10, createBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(16, backBtn, titleBlock, form, actionRow);
        card.setPadding(new Insets(20));
        card.setStyle(CARD_STYLE);

        VBox screen = new VBox(card);
        screen.setPadding(new Insets(20, 20, 12, 20));
        return screen;
    }

    private boolean isSavedTripName(String candidateName) {
        for (Trip t : loadedTrips) {
            if (t != null && t.name != null && t.name.equalsIgnoreCase(candidateName)) {
                return true;
            }
        }
        return false;
    }

    // --- Sub-Screen B (Accessed from Main Screen): Trip Planner & Forecast ---
    private VBox createTripPlannerScreen() {
        Button backBtn = new Button("← Back to Saved Trips");
        backBtn.setStyle(SECONDARY_BTN_STYLE);
        backBtn.setOnAction(e -> {
            refreshSavedTrips();
            switchScreen(ScreenView.SAVED_TRIPS);
        });

        activeTripLabel = new Label("Active Trip: None");
        activeTripLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Button saveBtn = new Button("Save Trip");
        saveBtn.setStyle(SECONDARY_BTN_STYLE);
        saveBtn.setOnAction(e -> {
            if (coordinator.trip == null) {
                postSummary("No active trip to save.");
                return;
            }
            coordinator.saveTrip();
            refreshSavedTrips();
            postSummary("Saved trip \"" + coordinator.trip.name + "\" to Save.txt.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(12, backBtn, activeTripLabel, spacer, saveBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Add city along route (hours converted to minutes internally)
        TextField cityField = new TextField();
        cityField.setPromptText("City (e.g., Moncton)");
        cityField.setPrefWidth(175);

        TextField hoursField = new TextField();
        hoursField.setPromptText("Hours (e.g., 1.5)");
        hoursField.setPrefWidth(120);

        Button addCityBtn = new Button("Add City");
        addCityBtn.setStyle(PRIMARY_BTN_STYLE);
        addCityBtn.setOnAction(e -> {
            if (coordinator.trip == null) {
                postSummary("Create or open a trip first.");
                return;
            }
            String cityName = cityField.getText().trim();
            if (cityName.isEmpty()) {
                postSummary("Enter a city name.");
                return;
            }
            try {
                double hours = Double.parseDouble(hoursField.getText().trim());
                if (!Double.isFinite(hours) || hours <= 0) {
                    throw new NumberFormatException();
                }
                int travelMinutes = (int) Math.round(hours * 60.0);
                if (!coordinator.addCity(cityName, travelMinutes, 0)) {
                    postSummary("Environment Canada could not find the city: " + cityName);
                    return;
                }
                weatherByCity.remove(cityName);
                cityField.clear();
                hoursField.clear();
                refreshRouteGraph();
                postSummary("Added " + cityName + " (" + hours + " hrs = " + travelMinutes + " mins).");
            } catch (NumberFormatException ex) {
                postSummary("Enter a valid positive number of hours (e.g., 1.5 or 2.5).");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                postSummary("Could not add city: " + ex.getMessage());
            }
        });

        HBox addCityRow = new HBox(10,
                new Label("Next City:"), cityField,
                new Label("Travel Hours:"), hoursField,
                addCityBtn
        );
        addCityRow.setAlignment(Pos.CENTER_LEFT);

        // Connected-dot route graph
        routeGraphContainer = new VBox(0);
        routeGraphContainer.setPadding(new Insets(10, 14, 10, 14));

        ScrollPane routeScroll = new ScrollPane(routeGraphContainer);
        routeScroll.setFitToWidth(true);
        routeScroll.setPrefHeight(210);
        routeScroll.setStyle(
                "-fx-background-color: #f8fafc; " +
                        "-fx-background: #f8fafc; " +
                        "-fx-border-color: #e2e8f0; " +
                        "-fx-border-radius: 8;"
        );

        // Stop controls for selected city dot
        TextField stopMinsField = new TextField("20");
        stopMinsField.setPrefWidth(70);

        Button setStopBtn = new Button("Set Stop");
        setStopBtn.setStyle(SECONDARY_BTN_STYLE);

        Button removeStopBtn = new Button("Remove Stop");
        removeStopBtn.setStyle(SECONDARY_BTN_STYLE);

        setStopBtn.setOnAction(e -> {
            if (coordinator.trip == null || selectedCityIndex <= 0 || selectedCityIndex >= coordinator.trip.cities.size()) {
                postSummary("Click a city dot after the origin first.");
                return;
            }
            try {
                int mins = Integer.parseInt(stopMinsField.getText().trim());
                if (mins < 0) throw new NumberFormatException();
                coordinator.addStop(selectedCityIndex, mins);
                refreshRouteGraph();
                postSummary("Set " + coordinator.trip.cities.get(selectedCityIndex).name + " as a " + mins + "-minute stop.");
            } catch (NumberFormatException ex) {
                postSummary("Enter a valid non-negative integer for stop minutes.");
            }
        });

        removeStopBtn.setOnAction(e -> {
            if (coordinator.trip == null || selectedCityIndex <= 0 || selectedCityIndex >= coordinator.trip.cities.size()) {
                postSummary("Click a city dot after the origin first.");
                return;
            }
            City target = coordinator.trip.cities.get(selectedCityIndex);
            target.removeStop();
            refreshRouteGraph();
            postSummary("Removed stop from " + target.name + ".");
        });

        HBox stopRow = new HBox(10,
                new Label("Stop Length (min):"), stopMinsField,
                setStopBtn, removeStopBtn
        );
        stopRow.setAlignment(Pos.CENTER_LEFT);

        // Date, start time, and forecast request
        DatePicker datePicker = new DatePicker(LocalDate.of(2026, 12, 15));
        TextField timeField = new TextField("9:00am");
        timeField.setPrefWidth(95);

        Button forecastBtn = new Button("Get Weather Plan");
        forecastBtn.setStyle(PRIMARY_BTN_STYLE);
        forecastBtn.setOnAction(e -> {
            if (coordinator.trip == null || coordinator.trip.cities == null || coordinator.trip.cities.size() < 2) {
                postSummary("Add an origin and at least one city before requesting a forecast.");
                return;
            }
            LocalDate date = datePicker.getValue();
            LocalTime time = parseStartTime(timeField.getText());
            if (date == null || time == null) {
                postSummary("Enter a valid date and start time (e.g., 9:00am).");
                return;
            }
            try {
                String planText = coordinator.requestForecast(LocalDateTime.of(date, time));
                cacheForecastEntries();
                refreshRouteGraph();
                postSummary(planText);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                cacheForecastEntries();
                refreshRouteGraph();
                
                String planText = coordinator.trip.prepDisplay();
                postSummary(planText + "\n\n" + ex.getMessage());
            }
        });

        HBox forecastRow = new HBox(10,
                new Label("Departure Date (UTC):"), datePicker,
                new Label("Start Time (UTC):"), timeField,
                forecastBtn
        );
        forecastRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12,
                topBar,
                new Separator(),
                addCityRow,
                routeScroll,
                stopRow,
                new Separator(),
                forecastRow
        );
        card.setPadding(new Insets(20));
        card.setStyle(CARD_STYLE);

        VBox screen = new VBox(card);
        screen.setPadding(new Insets(20, 20, 12, 20));
        return screen;
    }

    private void cacheForecastEntries() {
        weatherByCity.clear();
        if (coordinator.trip == null || coordinator.trip.plan == null) {
            return;
        }
        for (weatherPlan.ForecastEntry entry : coordinator.trip.plan.getForecastEntries()) {
            if (entry != null && entry.cityName != null) {
                weatherByCity.put(entry.cityName, entry);
            }
        }
    }

    private void refreshRouteGraph() {
        if (routeGraphContainer == null) {
            return;
        }
        routeGraphContainer.getChildren().clear();

        if (coordinator.trip == null || coordinator.trip.cities == null || coordinator.trip.cities.isEmpty()) {
            Label emptyLbl = new Label("No cities in this trip yet.");
            emptyLbl.setStyle("-fx-text-fill: #64748b;");
            routeGraphContainer.getChildren().add(emptyLbl);
            return;
        }

        List<City> cities = coordinator.trip.cities;
        DateTimeFormatter arrivalFmt = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.ENGLISH);

        for (int i = 0; i < cities.size(); i++) {
            City city = cities.get(i);
            boolean isOrigin = (i == 0);
            boolean isSelected = (i == selectedCityIndex);

            Circle dot = new Circle(7);
            if (isSelected) {
                dot.setFill(Color.web("#2563eb"));
                dot.setStroke(Color.web("#93c5fd"));
                dot.setStrokeWidth(3);
            } else if (isOrigin) {
                dot.setFill(Color.web("#0f172a"));
            } else if (city.stop) {
                dot.setFill(Color.web("#d97706"));
            } else {
                dot.setFill(Color.web("#64748b"));
            }

            VBox dotCol = new VBox();
            dotCol.setAlignment(Pos.TOP_CENTER);
            dotCol.setMinWidth(24);
            dotCol.setPrefWidth(24);

            HBox dotCenter = new HBox(dot);
            dotCenter.setAlignment(Pos.CENTER);
            dotCenter.setPadding(new Insets(4, 0, 0, 0));
            dotCol.getChildren().add(dotCenter);

            if (i < cities.size() - 1) {
                Line connector = new Line(0, 0, 0, 26);
                connector.setStroke(Color.web("#cbd5e1"));
                connector.setStrokeWidth(2.5);
                VBox.setMargin(connector, new Insets(2, 0, 0, 0));
                dotCol.getChildren().add(connector);
            }

            Label nameLabel = new Label(city.name);
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0f172a;");

            String tagText = isOrigin
                    ? "Origin"
                    : (city.stop ? "Stop (" + city.stopLength + " min)" : "No Stop");
            Label tagLabel = new Label(tagText);
            tagLabel.setStyle(
                    "-fx-font-size: 11px; " +
                            "-fx-padding: 2 7; " +
                            "-fx-background-radius: 999; " +
                            "-fx-background-color: " + (isOrigin ? "#e2e8f0" : (city.stop ? "#fef3c7" : "#f1f5f9")) + "; " +
                            "-fx-text-fill: " + (isOrigin ? "#1e293b" : (city.stop ? "#92400e" : "#475569")) + ";"
            );

            Label weatherLabel = new Label();
            if (isOrigin) {
                weatherLabel.setText("Departure point");
                weatherLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
            } else {
                weatherPlan.ForecastEntry entry = weatherByCity.get(city.name);
                if (entry != null) {
                    weatherLabel.setText("Arrival: " + entry.arrivalTime.format(arrivalFmt)
                            + " UTC  •  " + entry.chanceOfRain + "% precip");
                    weatherLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1d4ed8;");
                } else {
                    weatherLabel.setText("Forecast not requested yet");
                    weatherLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8;");
                }
            }

            Region pushRight = new Region();
            HBox.setHgrow(pushRight, Priority.ALWAYS);

            HBox row = new HBox(10, dotCol, nameLabel, tagLabel, pushRight, weatherLabel);
            row.setAlignment(isOrigin || i == cities.size() - 1 ? Pos.CENTER_LEFT : Pos.TOP_LEFT);
            row.setPadding(new Insets(2, 8, 2, 4));
            if (isSelected) {
                row.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 6;");
            }

            final int clickedIdx = i;
            row.setOnMouseClicked(e -> {
                selectedCityIndex = clickedIdx;
                refreshRouteGraph();
            });

            routeGraphContainer.getChildren().add(row);
        }
    }

    private void updateActiveTripLabel() {
        if (coordinator.trip == null) {
            activeTripLabel.setText("Active Trip: None");
        } else {
            activeTripLabel.setText("Active Trip: " + coordinator.trip.name);
        }
    }

    private void refreshSavedTrips() {
        loadedTrips.clear();
        try {
            ArrayList<Trip> trips = Trip.loadTrip();
            if (trips != null) {
                loadedTrips.addAll(trips);
            }
        } catch (Exception ignored) {
        }
        rebuildSavedTripButtons();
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