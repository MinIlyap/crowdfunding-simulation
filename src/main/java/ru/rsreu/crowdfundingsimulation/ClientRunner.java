package ru.rsreu.crowdfundingsimulation;

import ru.rsreu.crowdfundingsimulation.controller.CrowdfundingController;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;

public class ClientRunner {

    private static final int INITIAL_FUNDS = 1_000_000;
    private static final double INITIAL_INTEREST_RATE = 0.5;
    private static final int INITIAL_SIMULATION_DAYS = 30;

    public static void main(String[] args) {
        CrowdfundingModel model = new CrowdfundingModel(ClientRunner.INITIAL_FUNDS,
                ClientRunner.INITIAL_INTEREST_RATE,
                ClientRunner.INITIAL_SIMULATION_DAYS);
        CrowdfundingController controller = new CrowdfundingController(model);

        controller.createCampaign("Project A", 500_000, 80_000.0);
        controller.createCampaign("Project B", 300_000, 50_000.0);
        controller.startSimulation();

        try {
            Thread.sleep(10_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        controller.updateMarketing("Project A", 90_000.0);
        controller.triggerEvent(-0.1);

        try {
            Thread.sleep(10_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        }
        controller.stopSimulation();
    }
}