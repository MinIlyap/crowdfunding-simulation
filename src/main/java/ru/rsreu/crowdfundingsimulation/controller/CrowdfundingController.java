package ru.rsreu.crowdfundingsimulation.controller;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.data.SimulationData;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

import java.io.*;
import java.util.logging.Level;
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
        this.model.setSimulationStatus(SimulationStatus.STOPPED);
        this.model.stopSimulation();
    }

    public void updateCampaign(String name, double newTarget, double newBudget) {
        this.model.updateCampaignMarketing(name, newBudget);
        this.model.updateCampaignTarget(name, newTarget);

        this.logger.info(String.format("Company %s updated: target=%.2f, budget=%.2f",
                name, newTarget, newBudget));
    }

    public void saveSimulation(File file) {
        try {
            SimulationData data = model.getSimulationData();
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(data);
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Error saving simulation", e);
            throw new RuntimeException("Failed to save simulation: " + e.getMessage());
        }
    }

    public void loadSimulation(File file) {
        try {
            SimulationData data;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                data = (SimulationData) ois.readObject();
            }
            model.loadSimulationData(data);
        } catch (IOException | ClassNotFoundException e) {
            logger.log(Level.WARNING, "Error loading simulation", e);
            throw new RuntimeException("Failed to load simulation: " + e.getMessage());
        }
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

    public CrowdfundingModel getModel() {
        return model;
    }
}
