package ru.rsreu.crowdfundingsimulation;

import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import javafx.application.Application;
import javafx.stage.Stage;
import ru.rsreu.crowdfundingsimulation.controller.CrowdfundingController;
import ru.rsreu.crowdfundingsimulation.data.SimulationConstants;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.view.CrowdfundingView;

public class ClientRunner extends Application {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    @Override
    public void start(Stage primaryStage) {
        CrowdfundingModel model = new CrowdfundingModel(SimulationConstants.INITIAL_FOUNDS,
                                                        SimulationConstants.INITIAL_INTEREST,
                                                        SimulationConstants.INITIAL_SIMULATION_DAYS);
        CrowdfundingController controller = new CrowdfundingController(model);
        CrowdfundingView view = new CrowdfundingView(controller);

        view.initStage(primaryStage);

        controller.createCampaign(ClientRunner.RESOURCER.getString("client.runner.first.campaign"),
                50_000, 10_000);
        controller.createCampaign(ClientRunner.RESOURCER.getString("client.runner.second.campaign"),
                80_000, 15_000);
        controller.createCampaign(ClientRunner.RESOURCER.getString("client.runner.third.campaign"),
                30_000, 8_000);
    }

    public static void main(String[] args) {
        launch(args);
    }
}