package ru.rsreu.crowdfundingsimulation.model.task;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.model.Campaign;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.model.InvestmentPool;
import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

import java.util.List;
import java.util.logging.Logger;

public class AnalyticsTask implements Runnable {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private static final long ANALYTICS_DELAY_MS = 4500;

    private final List<Campaign> campaigns;
    private final InvestmentPool pool;
    private final CrowdfundingModel model;
    private volatile boolean running;
    private final Runnable stopSimulation;
    private final Logger logger = ProjectLogger.logger;

    public AnalyticsTask(List<Campaign> campaigns, InvestmentPool pool, CrowdfundingModel model,
                         boolean running, Runnable stopSimulation) {
        this.campaigns = campaigns;
        this.pool = pool;
        this.model = model;
        this.running = running;
        this.stopSimulation = stopSimulation;
    }

    @Override
    public void run() {
        while (this.running) {
            if (checkAllCampaignsDone()) {
                this.stopSimulation.run();
            }
            logSimulationState();
            pauseAnalytics();
        }
    }

    private boolean checkAllCampaignsDone() {
        synchronized (this.campaigns) {
            if (!this.running) {
                return true;
            }

            boolean allDone = true;
            int successfulCount = 0;
            int totalCount = this.campaigns.size();

            for (Campaign camp : this.campaigns) {
                if (camp.isSuccessful()) {
                    successfulCount++;
                } else {
                    allDone = false;

                    double progress = (camp.getFunds() / camp.getTarget()) * 100;
                    this.logger.info(String.format("Campaign %s: %.1f%% of target",
                            camp.getName(), progress));
                }
            }

            this.logger.info(String.format("Campaign status: %d/%d successful",
                    successfulCount, totalCount));

            if (allDone) {
                this.logger.info(AnalyticsTask.RESOURCER.getString("simulation.stopped.by.complete.scope"));
                this.model.setSimulationStatus(
                        SimulationStatus.COMPLETED_SUCCESS);
                return true;
            } else if (this.pool.getFunds() <= 0) {
                this.logger.info(AnalyticsTask.RESOURCER.getString("simulation.stopped.by.exhausted"));
                if (this.running) {
                    this.model.setSimulationStatus(
                            SimulationStatus.COMPLETED_NO_FUNDS
                    );
                }
                for (Campaign camp : this.campaigns) {
                    if (!camp.isSuccessful()) {
                        this.logger.info(String.format("Campaign %s did not reach its goal (%.2f/%.2f)",
                                camp.getName(), camp.getFunds(), camp.getTarget()));
                    }
                }
                return true;
            }
            return false;
        }
    }

    private void logSimulationState() {
        this.logger.info(String.format(AnalyticsTask.RESOURCER.getString("simulation.state"),
                this.pool.getFunds(), this.pool.getInterestIndex()));
    }

    private void pauseAnalytics() {
        try {
            Thread.sleep(AnalyticsTask.ANALYTICS_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            this.running = false;
        }
    }
}