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
        CrowdfundingModel model = new CrowdfundingModel(100000, 0.5, 15);
        CrowdfundingController controller = new CrowdfundingController(model);

        CrowdfundingView view = new CrowdfundingView(controller);

        Scene scene = new Scene(view, 1400, 800);
        primaryStage.setTitle("Crowdfunding Simulation");
        primaryStage.setScene(scene);
        primaryStage.show();

        controller.createCampaign("TechStart", 50000, 10000);
        controller.createCampaign("EcoProject", 80000, 15000);
        controller.createCampaign("FoodInnovation", 30000, 8000);

        primaryStage.setOnCloseRequest(e -> view.stopUpdates());
    }

    public static void main(String[] args) {
        launch(args);
    }
}