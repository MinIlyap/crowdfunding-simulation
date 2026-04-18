package ru.rsreu.crowdfundingsimulation.controller;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;

import java.util.logging.Logger;

public class CrowdfundingController {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final CrowdfundingModel model;
    private final Logger logger = ProjectLogger.logger;

    public CrowdfundingController(CrowdfundingModel model) {
        this.model = model;
    }

    public void createCampaign(String name, double target, double marketingBudget) {
        this.model.addCampaign(name, target, marketingBudget);
        this.logger.info(String.format(CrowdfundingController.RESOURCER.getString("campaign.created"),
                name, marketingBudget));
    }

    public void startSimulation() {
        this.model.startSimulation();
        this.logger.info(CrowdfundingController.RESOURCER.getString("simulation.started"));
    }

    public void stopSimulation() {
        this.model.stopSimulation();
    }

    public void updateMarketing(String name, double newBudget) {
        this.model.updateCampaignMarketing(name, newBudget);
        this.logger.info(String.format(CrowdfundingController.RESOURCER.getString("campaign.marketing_updated"),
                name, newBudget));
    }

    public void triggerEvent(double deltaInterest) {
        this.model.getPool().updateInterest(deltaInterest);
        this.logger.info(String.format(CrowdfundingController.RESOURCER.getString("event.interest_changed"),
                deltaInterest));
    }
}
