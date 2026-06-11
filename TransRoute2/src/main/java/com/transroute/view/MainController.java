package com.transroute.view;

import com.transroute.controller.FleetManager;
import com.transroute.model.*;
import com.transroute.util.ReceiptWriter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * JavaFX controller for MainView.fxml.
 * Week 9-10: JavaFX MVC – binds model data to the UI.
 */
public class MainController {

    // ── FXML Injections ───────────────────────────────────────────────────

    // Navigation
    @FXML private StackPane contentStack;
    @FXML private VBox paneFleet, paneRoutes, paneBooking, paneMaint;
    @FXML private Button navFleet, navRoutes, navBooking, navMaint;
    @FXML private Label lblActiveSection;

    // Fleet Tab
    @FXML private TableView<Vehicle>            tblFleet;
    @FXML private TableColumn<Vehicle,String>   colVehicleId, colType, colDriver, colRoute, colStatus;
    @FXML private TableColumn<Vehicle,Integer>  colCapacity, colBooked, colAvailable;

    // Dashboard stat cards
    @FXML private Label lblStatVehicles, lblStatTransit, lblStatSeats;

    // Route Assignment Tab
    @FXML private ComboBox<String> cmbVehicle, cmbRoute;
    @FXML private TextField        txtDriver;
    @FXML private Label            lblAssignResult, lblRouteDetail;

    // Booking Tab
    @FXML private TextField        txtPassengerName;
    @FXML private ComboBox<String> cmbBookVehicle, cmbFromStation, cmbToStation;
    @FXML private Label            lblBookResult;
    @FXML private TableView<Passenger>            tblPassengers;
    @FXML private TableColumn<Passenger,String>   colPid, colPname, colPvehicle, colPfrom, colPto, colPfare;
    @FXML private TableColumn<Passenger,Integer>  colPseat;

    // Maintenance Tab
    @FXML private ComboBox<String>   cmbMaintVehicle;
    @FXML private TextField          txtMaintDesc;
    @FXML private DatePicker         dpMaintDate;
    @FXML private Label              lblMaintResult;
    @FXML private TableView<MaintenanceTask>            tblMaintenance;
    @FXML private TableColumn<MaintenanceTask,String>   colTid, colTvehicle, colTdesc, colTdate, colTstatus;

    // Header / Status bar
    @FXML private Label lblSaveStatus, lblFleetCount, lblPassengerCount, lblMaintCount;

    // ── State ─────────────────────────────────────────────────────────────

    private FleetManager                  fm;
    private ObservableList<Vehicle>       fleetData       = FXCollections.observableArrayList();
    private ObservableList<Passenger>     passengerData   = FXCollections.observableArrayList();
    private ObservableList<MaintenanceTask> maintData     = FXCollections.observableArrayList();

    // Navigation state
    private Button[] navButtons;
    private VBox[] contentPanes;
    private static final String[] SECTION_TITLES = {
        "Fleet Dashboard", "Route Assignment",
        "Passenger Booking", "Maintenance"
    };

    // ── Initialisation ────────────────────────────────────────────────────

    /** Called by TransRouteApp after the FXML is loaded. */
    public void initData(FleetManager fleetManager) {
        this.fm = fleetManager;

        // Setup navigation arrays
        navButtons   = new Button[]{navFleet, navRoutes, navBooking, navMaint};
        contentPanes = new VBox[]{paneFleet, paneRoutes, paneBooking, paneMaint};

        setupFleetTable();
        setupPassengerTable();
        setupMaintenanceTable();
        switchToPane(0);
        refreshAll();
    }

    // ── Navigation ────────────────────────────────────────────────────────

    private void switchToPane(int index) {
        for (int i = 0; i < contentPanes.length; i++) {
            boolean active = (i == index);
            contentPanes[i].setVisible(active);
            contentPanes[i].setManaged(active);
            navButtons[i].getStyleClass().remove("nav-active");
        }
        navButtons[index].getStyleClass().add("nav-active");
        lblActiveSection.setText(SECTION_TITLES[index]);
    }

    @FXML private void handleNavFleet()    { switchToPane(0); }
    @FXML private void handleNavRoutes()   { switchToPane(1); }
    @FXML private void handleNavBooking()  { switchToPane(2); }
    @FXML private void handleNavMaint()    { switchToPane(3); }

    // ── Table Setup ───────────────────────────────────────────────────────

    private void setupFleetTable() {
        colVehicleId .setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colType      .setCellValueFactory(new PropertyValueFactory<>("type"));
        colDriver    .setCellValueFactory(new PropertyValueFactory<>("driverName"));
        colRoute     .setCellValueFactory(new PropertyValueFactory<>("routeId"));
        colCapacity  .setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colBooked    .setCellValueFactory(new PropertyValueFactory<>("seatsBooked"));

        colStatus.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus().getLabel()));

        colAvailable.setCellValueFactory(d ->
                new javafx.beans.property.SimpleIntegerProperty(
                        d.getValue().getAvailableSeats()).asObject());

        // Color-code status column
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                Vehicle v = getTableView().getItems().get(getIndex());
                setStyle("-fx-text-fill: " + v.getStatus().getHexColor()
                        + "; -fx-font-weight: bold;");
            }
        });

        tblFleet.setItems(fleetData);
    }

    private void setupPassengerTable() {
        colPid     .setCellValueFactory(new PropertyValueFactory<>("passengerId"));
        colPname   .setCellValueFactory(new PropertyValueFactory<>("name"));
        colPvehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colPfrom   .setCellValueFactory(new PropertyValueFactory<>("fromStation"));
        colPto     .setCellValueFactory(new PropertyValueFactory<>("toStation"));
        colPseat   .setCellValueFactory(new PropertyValueFactory<>("seatNumber"));
        colPfare   .setCellValueFactory(d ->
                new SimpleStringProperty(String.format("%.2f", d.getValue().getFare())));
        tblPassengers.setItems(passengerData);
    }

    private void setupMaintenanceTable() {
        colTid     .setCellValueFactory(new PropertyValueFactory<>("taskId"));
        colTvehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colTdesc   .setCellValueFactory(new PropertyValueFactory<>("description"));
        colTdate   .setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getScheduledDate().toString()));
        colTstatus .setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().isCompleted() ? "✓ Done" : "Pending"));
        tblMaintenance.setItems(maintData);
    }

    // ── Refresh ───────────────────────────────────────────────────────────

    private void refreshAll() {
        refreshFleet();
        refreshPassengers();
        refreshMaintenance();
        refreshCombos();
        updateStats();
    }

    private void refreshFleet() {
        fleetData.setAll(fm.getFleet());
    }

    private void refreshPassengers() {
        passengerData.setAll(fm.getPassengerLog().getEntries());
    }

    private void refreshMaintenance() {
        maintData.setAll(fm.getMaintenanceLog().getEntries());
    }

    private void refreshCombos() {
        List<String> ids = fm.getFleet().stream()
                .map(Vehicle::getVehicleId).collect(Collectors.toList());
        cmbVehicle    .setItems(FXCollections.observableArrayList(ids));
        cmbBookVehicle.setItems(FXCollections.observableArrayList(ids));
        cmbMaintVehicle.setItems(FXCollections.observableArrayList(ids));

        List<String> routeDisplays = fm.getAllRoutes().stream()
                .map(Route::getDisplayName).collect(Collectors.toList());
        cmbRoute.setItems(FXCollections.observableArrayList(routeDisplays));

        // Show route detail whenever selection changes
        cmbRoute.setOnAction(e -> {
            String sel = cmbRoute.getValue();
            if (sel == null) { lblRouteDetail.setText("Select a route to see details."); return; }
            String rid = sel.split(":")[0].trim();
            Route r = fm.getRoute(rid);
            if (r != null) {
                lblRouteDetail.setText(String.format(
                    "%s → %s  |  Distance: %.1f km  |  Est. travel time: %d min",
                    r.getOrigin(), r.getDestination(), r.getDistanceKm(), r.getEstimatedMinutes()));
            }
        });

        List<String> stations = fm.getAllRoutes().stream()
                .flatMap(r -> List.of(r.getOrigin(), r.getDestination()).stream())
                .distinct().sorted().collect(Collectors.toList());
        cmbFromStation.setItems(FXCollections.observableArrayList(stations));
        cmbToStation  .setItems(FXCollections.observableArrayList(stations));
    }

    private void updateStats() {
        // Header badges
        lblFleetCount    .setText(String.valueOf(fm.getFleet().size()));
        lblPassengerCount.setText(String.valueOf(fm.getPassengerLog().size()));
        lblMaintCount    .setText(String.valueOf(fm.getMaintenanceLog().size()));

        // Dashboard summary cards
        lblStatVehicles.setText(String.valueOf(fm.getFleet().size()));
        long inTransit = fm.getFleet().stream()
                .filter(v -> v.getStatus() == VehicleStatus.TRANSIT).count();
        lblStatTransit.setText(String.valueOf(inTransit));
        int availSeats = fm.getFleet().stream()
                .mapToInt(Vehicle::getAvailableSeats).sum();
        lblStatSeats.setText(String.valueOf(availSeats));
    }

    // ── Fleet Tab Handlers ─────────────────────────────────────────────────

    @FXML private void handleAddBus() {
        String id = "BUS-" + String.format("%03d", fm.getFleet().size() + 1);
        fm.addVehicle(new IntercityBus(id, 45));
        refreshAll();
    }

    @FXML private void handleAddShuttle() {
        String id = "SHT-" + String.format("%03d", fm.getFleet().size() + 1);
        fm.addVehicle(new CityShuttle(id, 20));
        refreshAll();
    }

    @FXML private void handleAddTrain() {
        String id = "TRN-" + String.format("%03d", fm.getFleet().size() + 1);
        fm.addVehicle(new MetroTrain(id, 200));
        refreshAll();
    }

    @FXML private void handleRemoveVehicle() {
        Vehicle sel = tblFleet.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert("Select a vehicle to remove."); return; }
        fm.removeVehicle(sel.getVehicleId());
        refreshAll();
    }

    // ── Route Assignment Handlers ─────────────────────────────────────────

    @FXML private void handleAssignRoute() {
        String vid    = cmbVehicle.getValue();
        String rdisplay = cmbRoute.getValue();
        String driver = txtDriver.getText().trim();

        if (vid == null || rdisplay == null || driver.isEmpty()) {
            lblAssignResult.setText("⚠️  Please fill all fields.");
            lblAssignResult.setStyle("-fx-text-fill: #EF5350;");
            return;
        }
        String routeId = rdisplay.split(":")[0].trim();
        fm.assignRouteAndDriver(vid, routeId, driver);
        lblAssignResult.setText("✅  Assigned " + driver + " to " + vid + " on route " + routeId);
        lblAssignResult.setStyle("-fx-text-fill: #26C6A6;");
        refreshAll();
    }

    @FXML private void handleClearAssignment() {
        cmbVehicle.setValue(null);
        cmbRoute.setValue(null);
        txtDriver.clear();
        lblAssignResult.setText("");
        lblRouteDetail.setText("Select a route to see details.");
    }

    // ── Booking Handlers ──────────────────────────────────────────────────

    @FXML private void handleBook() {
        String name  = txtPassengerName.getText().trim();
        String vid   = cmbBookVehicle.getValue();
        String from  = cmbFromStation.getValue();
        String to    = cmbToStation.getValue();

        if (name.isEmpty() || vid == null || from == null || to == null) {
            setBookResult("⚠️  Please fill all booking fields.", false);
            return;
        }
        if (from.equals(to)) {
            setBookResult("⚠️  From and To stations cannot be the same.", false);
            return;
        }

        Passenger p = fm.bookPassenger(vid, name, from, to);
        if (p == null) {
            setBookResult("❌  Booking failed. Vehicle may be full or not found.", false);
        } else {
            setBookResult(String.format("✅  Booked %s | Seat %d | Fare ₹%.2f | ID: %s",
                    p.getName(), p.getSeatNumber(), p.getFare(), p.getPassengerId()), true);
            txtPassengerName.clear();
            refreshAll();
        }
    }

    @FXML private void handlePrintReceipt() {
        Passenger sel = tblPassengers.getSelectionModel().getSelectedItem();
        if (sel == null) { setBookResult("⚠️  Select a passenger to print receipt.", false); return; }

        Optional<Vehicle> vOpt = fm.findVehicle(sel.getVehicleId());
        if (vOpt.isEmpty()) return;

        try {
            ReceiptWriter.writeReceipt(sel, vOpt.get());
            setBookResult("🖨️  Receipt written to receipts.txt for " + sel.getName(), true);
        } catch (IOException e) {
            setBookResult("❌  Failed to write receipt: " + e.getMessage(), false);
        }
    }

    @FXML private void handleManifest() {
        String vid = cmbBookVehicle.getValue();
        if (vid == null) { setBookResult("⚠️  Select a vehicle to export manifest.", false); return; }

        Optional<Vehicle> vOpt = fm.findVehicle(vid);
        if (vOpt.isEmpty()) return;

        List<Passenger> passengers = fm.getPassengerLog().getEntries().stream()
                .filter(p -> p.getVehicleId().equals(vid))
                .collect(Collectors.toList());

        try {
            ReceiptWriter.writeManifest(vOpt.get(), passengers);
            setBookResult("📋  Manifest written to manifest.txt (" + passengers.size() + " passengers).", true);
        } catch (IOException e) {
            setBookResult("❌  Failed to write manifest: " + e.getMessage(), false);
        }
    }

    private void setBookResult(String msg, boolean success) {
        lblBookResult.setText(msg);
        lblBookResult.setStyle("-fx-text-fill: " + (success ? "#27ae60" : "#e74c3c") + ";");
    }

    // ── Maintenance Handlers ──────────────────────────────────────────────

    @FXML private void handleScheduleMaintenance() {
        String vid  = cmbMaintVehicle.getValue();
        String desc = txtMaintDesc.getText().trim();
        LocalDate date = dpMaintDate.getValue();

        if (vid == null || desc.isEmpty() || date == null) {
            lblMaintResult.setText("⚠️  Please fill all maintenance fields.");
            lblMaintResult.setStyle("-fx-text-fill: #EF5350;");
            return;
        }

        MaintenanceTask task = fm.scheduleMaintenanceTask(vid, desc, date);
        if (task != null) {
            lblMaintResult.setText("✅  Task " + task.getTaskId() + " scheduled for " + vid);
            lblMaintResult.setStyle("-fx-text-fill: #26C6A6;");
            txtMaintDesc.clear();
            dpMaintDate.setValue(null);
            refreshAll();
        } else {
            lblMaintResult.setText("❌  Vehicle not found.");
            lblMaintResult.setStyle("-fx-text-fill: #EF5350;");
        }
    }

    // ── Save Handler ───────────────────────────────────────────────────────

    @FXML private void handleSave() {
        try {
            fm.saveToFile();
            lblSaveStatus.setText("Saved ✓");
            lblSaveStatus.setStyle("-fx-text-fill: #26C6A6;");
        } catch (IOException e) {
            lblSaveStatus.setText("Save Failed!");
            lblSaveStatus.setStyle("-fx-text-fill: #EF5350;");
        }
    }

    // ── Utility ───────────────────────────────────────────────────────────

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
