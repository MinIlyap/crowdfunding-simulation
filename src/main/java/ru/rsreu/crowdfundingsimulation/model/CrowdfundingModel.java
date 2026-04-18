package ru.rsreu.crowdfundingsimulation.model;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class CrowdfundingModel {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final List<Campaign> campaigns = new ArrayList<>();
    private final InvestmentPool pool;
    private volatile boolean running = false;
    private int currentDay = 0;
    private final int simulationDays;
    private ExecutorService executor;
    private final Logger logger = ProjectLogger.logger;

    public CrowdfundingModel(double initialFunds, double initialInterest, int simulationDays) {
        this.pool = new InvestmentPool(initialFunds, initialInterest);
        this.simulationDays = simulationDays;
    }

    public synchronized void addCampaign(String name, double target, double marketingBudget) {
        this.campaigns.add(new Campaign(name, target, marketingBudget));
    }

    public void startSimulation() {
        if (this.running) {
            return;
        }
        this.running = true;

        this.executor = Executors.newVirtualThreadPerTaskExecutor();
        this.executor.submit(new CampaignsTask(this.campaigns, this.pool, this.running));
        this.executor.submit(new EventsTask(this.pool,this.running, this));
        this.executor.submit(new AnalyticsTask(this.campaigns, this.pool, this.running, this::stopSimulation));
    }

    public void stopSimulation() {
        this.running = false;
        if (this.executor != null) {
            this.executor.shutdown();
            try {
                if (!this.executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    this.executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                this.executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    public void incrementDay() {
        this.currentDay++;
        if (this.currentDay >= this.simulationDays) {
            this.logger.info(CrowdfundingModel.RESOURCER.getString("simulation.stopped.by.time"));
            stopSimulation();
        }
    }

    public synchronized void updateCampaignMarketing(String name, double newBudget) {
        for (Campaign camp : this.campaigns) {
            if (camp.getName().equals(name)) {
                camp.setMarketingBudget(newBudget);
                break;
            }
        }
    }

    public synchronized List<Campaign> getCampaigns() {
        return new ArrayList<>(this.campaigns);
    }

    public InvestmentPool getPool() {
        return this.pool;
    }
}