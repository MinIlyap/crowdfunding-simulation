package ru.rsreu.crowdfundingsimulation.data;

import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SimulationData implements Serializable {
    private static final long serialVersionUID = 1L;

    private double poolFunds;
    private double poolInterest;
    private int currentDay;
    private SimulationStatus simulationStatus;
    private List<CampaignData> campaigns;

    public SimulationData() {
        this.campaigns = new ArrayList<>();
    }

    public double getPoolFunds() { return this.poolFunds; }
    public void setPoolFunds(double poolFunds) { this.poolFunds = poolFunds; }

    public double getPoolInterest() { return this.poolInterest; }
    public void setPoolInterest(double poolInterest) { this.poolInterest = poolInterest; }

    public int getCurrentDay() { return this.currentDay; }
    public void setCurrentDay(int currentDay) { this.currentDay = currentDay; }

    public SimulationStatus getSimulationStatus() { return this.simulationStatus; }
    public void setSimulationStatus(SimulationStatus simulationStatus) { this.simulationStatus = simulationStatus; }

    public List<CampaignData> getCampaigns() { return this.campaigns; }
    public void setCampaigns(List<CampaignData> campaigns) { this.campaigns = campaigns; }
}
