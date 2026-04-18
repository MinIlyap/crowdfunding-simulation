package ru.rsreu.crowdfundingsimulation.model;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.data.CampaignData;
import ru.rsreu.crowdfundingsimulation.data.SimulationData;
import ru.rsreu.crowdfundingsimulation.listener.CampaignChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.FundsChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.PoolChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.SimulationChangeListener;
import ru.rsreu.crowdfundingsimulation.model.task.AnalyticsTask;
import ru.rsreu.crowdfundingsimulation.model.task.CampaignsTask;
import ru.rsreu.crowdfundingsimulation.model.task.EventsTask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class CrowdfundingModel {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final List<FundsChangeListener> fundsListeners = new ArrayList<>();
    private final List<SimulationChangeListener> simListeners = new ArrayList<>();
    private final List<CampaignChangeListener> campListeners = new ArrayList<>();
    private final List<Campaign> campaigns = new ArrayList<>();
    private final InvestmentPool pool;
    private volatile boolean running = false;
    private int currentDay = 0;
    private final int simulationDays;
    private ExecutorService executor;

    private final Logger logger = ProjectLogger.logger;

    private volatile SimulationStatus simulationStatus = SimulationStatus.STOPPED;

    public CrowdfundingModel(double initialFunds, double initialInterest, int simulationDays) {
        this.pool = new InvestmentPool(initialFunds, initialInterest);
        this.simulationDays = simulationDays;
    }

    public SimulationData getSimulationData() {
        SimulationData data = new SimulationData();
        data.setPoolFunds(this.pool.getFunds());
        data.setPoolInterest(this.pool.getInterestIndex());
        data.setCurrentDay(this.currentDay);
        data.setSimulationStatus(this.simulationStatus);

        List<CampaignData> campaignDataList = new ArrayList<>();
        synchronized (this.campaigns) {
            for (Campaign campaign : this.campaigns) {
                campaignDataList.add(campaign.toData());
            }
        }
        data.setCampaigns(campaignDataList);

        return data;
    }

    public void loadSimulationData(SimulationData data) {
        stopSimulation();

        synchronized (this.campaigns) {
            for (CampaignChangeListener listener : this.campListeners) {
                listener.onCampaignsCleared();
            }
            this.campaigns.clear();

            long maxId = 1;
            for (CampaignData campaignData : data.getCampaigns()) {
                Campaign campaign = new Campaign(campaignData);
                this.campaigns.add(campaign);
                for (CampaignChangeListener listener : this.campListeners) {
                    listener.onCampaignAdded(campaign.getId(), campaign.getName(), campaign.getTarget(), campaign.getMarketingBudget());
                }
                maxId = Math.max(maxId, campaign.getId());

                if (campaign.getFunds() > 0) {
                    notifyFundsAdded(campaign.getId(), campaign.getFunds());
                }
            }
            Campaign.nextId = maxId + 1;
        }

        this.pool.setFunds(data.getPoolFunds());
        this.pool.setInterestIndex(data.getPoolInterest());

        this.currentDay = data.getCurrentDay();
        for (SimulationChangeListener listener : this.simListeners) {
            listener.onCurrentDayChanged(this.currentDay);
        }

        this.simulationStatus = data.getSimulationStatus();
        for (SimulationChangeListener listener : this.simListeners) {
            listener.onSimulationStatusChanged(this.simulationStatus);
        }
    }

    public synchronized void addCampaign(String name, double target, double marketingBudget) {
        Campaign newCampaign = new Campaign(name, target, marketingBudget);
        this.campaigns.add(newCampaign);
        for (CampaignChangeListener listener : this.campListeners) {
            listener.onCampaignAdded(newCampaign.getId(), name, target, marketingBudget);
        }
    }

    public synchronized void updateCampaignTarget(long id, double newTarget) {
        for (Campaign camp : this.campaigns) {
            if (camp.getId() == id) {
                camp.setTarget(newTarget);
                for (CampaignChangeListener listener : this.campListeners) {
                    listener.onCampaignTargetChanged(id, newTarget);
                }
                break;
            }
        }
    }

    public synchronized void updateCampaignMarketing(long id, double newBudget) {
        for (Campaign camp : this.campaigns) {
            if (camp.getId() == id) {
                camp.setMarketingBudget(newBudget);
                for (CampaignChangeListener listener : this.campListeners) {
                    listener.onCampaignMarketingChanged(id, newBudget);
                }
                break;
            }
        }
    }

    public void addFundsChangeListener(FundsChangeListener listener) {
        this.fundsListeners.add(listener);
    }

    public void removeFundsChangeListener(FundsChangeListener listener) {
        this.fundsListeners.remove(listener);
    }

    public void addPoolChangeListener(PoolChangeListener listener) {
        this.pool.addChangeListener(listener);
    }

    public void removePoolChangeListener(PoolChangeListener listener) {
        this.pool.removeChangeListener(listener);
    }

    public void addSimulationChangeListener(SimulationChangeListener listener) {
        this.simListeners.add(listener);
    }

    public void removeSimulationChangeListener(SimulationChangeListener listener) {
        this.simListeners.remove(listener);
    }

    public void addCampaignChangeListener(CampaignChangeListener listener) {
        this.campListeners.add(listener);
    }

    public void removeCampaignChangeListener(CampaignChangeListener listener) {
        this.campListeners.remove(listener);
    }

    public void notifyFundsAdded(long campaignId, double amount) {
        for (FundsChangeListener listener : this.fundsListeners) {
            listener.onFundsAdded(campaignId, amount);
        }
    }

    public void notifyFundsReturned(long campaignId, double amount) {
        for (FundsChangeListener listener : this.fundsListeners) {
            listener.onFundsReturned(campaignId, amount);
        }
    }

    public void notifyCurrentState() {
        this.pool.notifyCurrentState();

        for (SimulationChangeListener listener : this.simListeners) {
            listener.onCurrentDayChanged(this.currentDay);
            listener.onSimulationStatusChanged(this.simulationStatus);
        }

        for (CampaignChangeListener listener : this.campListeners) {
            listener.onCampaignsCleared();
        }

        synchronized (this.campaigns) {
            for (Campaign campaign : this.campaigns) {
                for (CampaignChangeListener listener : this.campListeners) {
                    listener.onCampaignAdded(campaign.getId(), campaign.getName(), campaign.getTarget(), campaign.getMarketingBudget());
                }

                if (campaign.getFunds() > 0) {
                    notifyFundsAdded(campaign.getId(), campaign.getFunds());
                }
            }
        }
    }

    public void setSimulationStatus(SimulationStatus status) {
        if (this.simulationStatus == SimulationStatus.STOPPED && status != SimulationStatus.STOPPED) {
            return;
        }
        this.simulationStatus = status;
        for (SimulationChangeListener listener : this.simListeners) {
            listener.onSimulationStatusChanged(status);
        }
    }

    public void startSimulation() {
        this.logger.info(CrowdfundingModel.RESOURCER.getString("simulation.started"));

        if (this.running) {
            return;
        }
        this.running = true;
        this.simulationStatus = SimulationStatus.RUNNING;
        for (SimulationChangeListener listener : this.simListeners) {
            listener.onSimulationStatusChanged(this.simulationStatus);
        }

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
        for (SimulationChangeListener listener : this.simListeners) {
            listener.onCurrentDayChanged(this.currentDay);
        }
    }

    public int getCurrentDay() {
        return this.currentDay;
    }

    public int getSimulationDays() {
        return this.simulationDays;
    }
}