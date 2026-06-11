package com.transroute;

import com.transroute.controller.FleetManager;
import com.transroute.view.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Application entry point.
 * Week 9-10: JavaFX – loads the primary FXML scene.
 */
public class TransRouteApp extends Application {

    private FleetManager fleetManager;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Week 6: Load persisted state, or create fresh FleetManager
        fleetManager = FleetManager.loadFromFile();

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/transroute/view/MainView.fxml"));
        Parent root = loader.load();

        // Inject the FleetManager into the controller
        MainController controller = loader.getController();
        controller.initData(fleetManager);

        Scene scene = new Scene(root, 1240, 760);
        scene.getStylesheets().add(
                getClass().getResource("/com/transroute/css/style.css").toExternalForm());

        primaryStage.setTitle("TransRoute – Regional Transit Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1060);
        primaryStage.setMinHeight(660);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Week 6: Auto-save on close
        try {
            fleetManager.saveToFile();
            System.out.println("Fleet data saved.");
        } catch (Exception e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
