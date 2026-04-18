package ru.rsreu.crowdfundingsimulation.model.task;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.data.SimulationConstants;
import ru.rsreu.crowdfundingsimulation.model.Campaign;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.model.InvestmentPool;

import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CampaignsTask implements Runnable {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final List<Campaign> campaigns;
    private final InvestmentPool pool;
    private final CrowdfundingModel model;
    private volatile boolean running;
    private final Logger logger = ProjectLogger.logger;

    public CampaignsTask(List<Campaign> campaigns, InvestmentPool pool, CrowdfundingModel model, boolean running) {
        this.campaigns = campaigns;
        this.pool = pool;
        this.model = model;
        this.running = running;
    }

    @Override
    public void run() {
        Random rand = new Random();
        while (this.running) {
            double totalMarketing = calculateTotalMarketing();
            processAllCampaigns(rand, totalMarketing);
            pauseStep();
        }
    }

    private double calculateTotalMarketing() {
        double total = 0;
        synchronized (this.campaigns) {
            for (Campaign camp : this.campaigns) {
                if (!camp.isSuccessful()) {
                    total += camp.getMarketingBudget();
                }
            }
        }
        return total;
    }

    private void processAllCampaigns(Random rand, double totalMarketing) {
        synchronized (this.campaigns) {
            for (Campaign camp : this.campaigns) {
                if (!camp.isSuccessful()) {
                    double allocation = this.pool.allocateToCampaign(camp.getMarketingBudget(), totalMarketing);
                    this.logger.log(Level.INFO, CampaignsTask.RESOURCER.getString("campaign.allocation"),
                            new Object[] {camp.getName(), allocation});
                    camp.addFunds(allocation);

                    this.model.notifyFundsAdded(camp.getName(), allocation);
                }

                camp.handleRandomReturn(rand, pool, model);
            }
        }
    }

    private void pauseStep() {
        try {
            Thread.sleep(SimulationConstants.STEP_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            this.running = false;
        }
    }
}