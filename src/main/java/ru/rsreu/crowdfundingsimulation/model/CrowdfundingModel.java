package ru.rsreu.crowdfundingsimulation.model;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ru.rsreu.crowdfundingsimulation.listener.FundsChangeListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class CrowdfundingModel {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final List<FundsChangeListener> fundsListeners = new ArrayList<>();

    private final ObservableList<Campaign> campaigns = FXCollections.observableArrayList();
    private final InvestmentPool pool;
    private volatile boolean running = false;
    private int currentDay = 0;
    private final int simulationDays;
    private ExecutorService executor;
    private final Logger logger = ProjectLogger.logger;

    private volatile SimulationStatus simulationStatus = SimulationStatus.STOPPED;

    public enum SimulationStatus {
        RUNNING("Запущена"),
        STOPPED("Остановлена"),
        COMPLETED_SUCCESS("Завершена (все кампании успешны)"),
        COMPLETED_TIME("Завершена (достигнут лимит дней)"),
        COMPLETED_NO_FUNDS("Завершена (средства пула исчерпаны)");

        private final String description;

        SimulationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public SimulationStatus getSimulationStatus() {
        return simulationStatus;
    }

    public void setSimulationStatus(SimulationStatus status) {
        if (this.simulationStatus == SimulationStatus.STOPPED && status != SimulationStatus.STOPPED) {
            return;
        }
        this.simulationStatus = status;
    }

    public void forceSetSimulationStatus(SimulationStatus status) {
        this.simulationStatus = status;
    }

    public CrowdfundingModel(double initialFunds, double initialInterest, int simulationDays) {
        this.pool = new InvestmentPool(initialFunds, initialInterest);
        this.simulationDays = simulationDays;
    }

    public synchronized void addCampaign(String name, double target, double marketingBudget) {
        Campaign newCampaign = new Campaign(name, target, marketingBudget);
        this.campaigns.add(newCampaign);
    }

    public synchronized void updateCampaignTarget(String name, double newTarget) {
        for (Campaign camp : this.campaigns) {
            if (camp.getName().equals(name)) {
                camp.setTarget(newTarget);
                break;
            }
        }
    }

    public void addFundsChangeListener(FundsChangeListener listener) {
        fundsListeners.add(listener);
    }

    public void removeFundsChangeListener(FundsChangeListener listener) {
        fundsListeners.remove(listener);
    }

    public void notifyFundsAdded(String campaignName, double amount) {
        for (FundsChangeListener listener : fundsListeners) {
            listener.onFundsAdded(campaignName, amount);
        }
    }

    public void notifyFundsReturned(String campaignName, double amount) {
        for (FundsChangeListener listener : fundsListeners) {
            listener.onFundsReturned(campaignName, amount);
        }
    }

    public void startSimulation() {
        if (this.running) {
            return;
        }
        this.running = true;
        this.simulationStatus = SimulationStatus.RUNNING;

        this.executor = Executors.newVirtualThreadPerTaskExecutor();
        this.executor.submit(new CampaignsTask(this.campaigns, this.pool, this, this.running));
        this.executor.submit(new EventsTask(this.pool,this.running, this));
        this.executor.submit(new AnalyticsTask(this.campaigns, this.pool, this, this.running, this::stopSimulation));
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

    public ObservableList<Campaign> getCampaigns() {
        return this.campaigns;
    }

    public int getCurrentDay() {
        return this.currentDay;
    }

    public int getSimulationDays() {
        return this.simulationDays;
    }

    public InvestmentPool getPool() {
        return this.pool;
    }
}