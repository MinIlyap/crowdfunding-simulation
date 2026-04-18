package ru.rsreu.crowdfundingsimulation.model;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;

import java.util.List;
import java.util.logging.Logger;

public class AnalyticsTask implements Runnable {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private static final long ANALYTICS_DELAY_MS = 2000;

    private final List<Campaign> campaigns;
    private final InvestmentPool pool;
    private volatile boolean running;
    private final Runnable stopSimulation;
    private final Logger logger = ProjectLogger.logger;

    public AnalyticsTask(List<Campaign> campaigns, InvestmentPool pool, boolean running, Runnable stopSimulation) {
        this.campaigns = campaigns;
        this.pool = pool;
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
            boolean allDone = true;

            for (Campaign camp : this.campaigns) {
                if (!camp.isSuccessful()) {
                    if (this.pool.getFunds() <= 0) {
                        this.logger.info(AnalyticsTask.RESOURCER.getString("simulation.stopped.by.exhausted"));
                        return true;
                    }
                    allDone = false;
                }
            }

            if (allDone) {
                this.logger.info(AnalyticsTask.RESOURCER.getString("simulation.stopped.by.complete.scope"));
            }
            return allDone;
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
