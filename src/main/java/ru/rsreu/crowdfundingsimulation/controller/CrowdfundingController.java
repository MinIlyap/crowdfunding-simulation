package ru.rsreu.crowdfundingsimulation.controller;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.data.SimulationData;
import ru.rsreu.crowdfundingsimulation.listener.CampaignChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.FundsChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.PoolChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.SimulationChangeListener;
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
        this.logger.log(Level.INFO, CrowdfundingController.RESOURCER.getString("campaign.created"),
                new Object[] {name, marketingBudget});
    }

    public void updateCampaign(String name, double newTarget, double newBudget) {
        this.model.updateCampaignMarketing(name, newBudget);
        this.model.updateCampaignTarget(name, newTarget);

        this.logger.log(Level.INFO, CrowdfundingController.RESOURCER.getString("campaign.update"),
                new Object[] {name, newTarget, newBudget});
    }

    public void saveSimulation(File file) {
        try {
            SimulationData data = model.getSimulationData();
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(data);
            }
        } catch (IOException e) {
            this.logger.log(Level.WARNING, CrowdfundingController.RESOURCER.getString("saving.error"), e);
            throw new RuntimeException(CrowdfundingController.RESOURCER.getString("saving.failed")
                    + e.getMessage());
        }
    }

    public void loadSimulation(File file) {
        try {
            SimulationData data;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                data = (SimulationData) ois.readObject();
            }
            this.model.loadSimulationData(data);
        } catch (IOException | ClassNotFoundException e) {
            this.logger.log(Level.WARNING, CrowdfundingController.RESOURCER.getString("loading.error") , e);
            throw new RuntimeException(CrowdfundingController.RESOURCER.getString("loading.failed")
                    + e.getMessage());
        }
    }

    public void startSimulation() {
        this.model.startSimulation();
    }

    public void stopSimulation() {
        this.model.setSimulationStatus(SimulationStatus.STOPPED);
        this.model.stopSimulation();
    }

    public void addFundsChangeListener(FundsChangeListener listener) {
        this.model.addFundsChangeListener(listener);
    }

    public void removeFundsChangeListener(FundsChangeListener listener) {
        this.model.removeFundsChangeListener(listener);
    }

    public void addPoolChangeListener(PoolChangeListener listener) {
        this.model.addPoolChangeListener(listener);
    }

    public void removePoolChangeListener(PoolChangeListener listener) {
        this.model.removePoolChangeListener(listener);
    }

    public void addSimulationChangeListener(SimulationChangeListener listener) {
        this.model.addSimulationChangeListener(listener);
    }

    public void removeSimulationChangeListener(SimulationChangeListener listener) {
        this.model.removeSimulationChangeListener(listener);
    }

    public void addCampaignChangeListener(CampaignChangeListener listener) {
        this.model.addCampaignChangeListener(listener);
    }

    public void removeCampaignChangeListener(CampaignChangeListener listener) {
        this.model.removeCampaignChangeListener(listener);
    }

    public void notifyInitialState() {
        this.model.notifyCurrentState();
    }
}
