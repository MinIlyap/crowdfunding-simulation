package ru.rsreu.crowdfundingsimulation;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.rsreu.crowdfundingsimulation.controller.CrowdfundingController;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.view.CrowdfundingView;

public class ClientRunner extends Application {
    @Override
    public void start(Stage primaryStage) {
        CrowdfundingModel model = new CrowdfundingModel(100_000, 0.5, 15);
        CrowdfundingController controller = new CrowdfundingController(model);

        CrowdfundingView view = new CrowdfundingView(controller);

        Scene scene = new Scene(view, 1400, 800);
        primaryStage.setTitle("Crowdfunding Simulation");
        primaryStage.setScene(scene);
        primaryStage.show();

        controller.createCampaign("TechStart", 50_000, 10_000);
        controller.createCampaign("EcoProject", 80_000, 15_000);
        controller.createCampaign("FoodInnovation", 30_000, 8_000);

        primaryStage.setOnCloseRequest(e -> {
            view.stopUpdates();
            controller.stopSimulation();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}