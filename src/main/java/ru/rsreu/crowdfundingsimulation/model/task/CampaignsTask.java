package ru.rsreu.crowdfundingsimulation.model.task;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.model.Campaign;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.model.InvestmentPool;

import java.util.List;
import java.util.Random;
import java.util.logging.Logger;

public class CampaignsTask implements Runnable {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private static final double RETURN_PROBABILITY = 0.10;
    private static final long STEP_DELAY_MS = 3000;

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
                    this.logger.info(String.format(CampaignsTask.RESOURCER.getString("campaign.allocation"),
                            camp.getName(), allocation));
                    camp.addFunds(allocation);

                    this.model.notifyFundsAdded(camp.getName(), allocation);
                }

                handleRandomReturn(rand, camp);
            }
        }
    }

    private void handleRandomReturn(Random rand, Campaign camp) {
        if (rand.nextDouble() < CampaignsTask.RETURN_PROBABILITY) {
            double minReturnAmount = camp.getFunds() * 0.10;
            double maxReturnAmountRange = camp.getFunds() * 0.30;

            double returnAmount = rand.nextDouble() * maxReturnAmountRange + minReturnAmount;

            double returned = camp.returnFunds(returnAmount);
            this.pool.returnFunds(returned);
            logger.info(String.format(CampaignsTask.RESOURCER.getString("campaign.return"),
                    camp.getName(), returned));

            model.notifyFundsReturned(camp.getName(), returned);
        }
    }

    private void pauseStep() {
        try {
            Thread.sleep(CampaignsTask.STEP_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            this.running = false;
        }
    }
}