package ru.rsreu.crowdfundingsimulation.model;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.data.CampaignData;
import ru.rsreu.crowdfundingsimulation.data.SimulationConstants;

import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Campaign {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();
    static long nextId = 1;

    private final long id;
    private final String name;
    private double target;
    private double funds;
    private double marketingBudget;

    private final Logger logger = ProjectLogger.logger;

    public Campaign(String name, double target, double marketingBudget) {
        this.id = Campaign.nextId++;
        this.name = name;
        this.target = target;
        this.marketingBudget = marketingBudget;
        this.funds = 0;
    }

    public Campaign(CampaignData data) {
        this.id = data.getId();
        this.name = data.getName();
        this.target = data.getTarget();
        this.marketingBudget = data.getMarketingBudget();
        this.funds = data.getFunds();
    }

    public CampaignData toData() {
        return new CampaignData(
                getId(),
                this.name,
                getTarget(),
                getFunds(),
                getMarketingBudget());
    }

    public void addFunds(double amount) {
        this.funds += amount;
    }

    public double returnFunds(double amount) {
        if (amount > this.funds) {
            amount = this.funds;
        }

        this.funds -= amount;
        return amount;
    }

    public void handleRandomReturn(Random rand, InvestmentPool pool, CrowdfundingModel model) {
        if (rand.nextDouble() < SimulationConstants.RETURN_PROBABILITY) {
            double minReturnAmount = funds * SimulationConstants.MIN_RETURN_PERCENT;
            double maxReturnAmountRange = funds * SimulationConstants.MAX_RETURN_PERCENT_RANGE;
            double returnAmount = rand.nextDouble() * maxReturnAmountRange + minReturnAmount;

            double returned = returnFunds(returnAmount);
            pool.returnFunds(returned);
            logger.log(Level.INFO, Campaign.RESOURCER.getString("campaign.return"),
                    new Object[]{name, returned});
            model.notifyFundsReturned(this.id, returned);
        }
    }

    public boolean isSuccessful() {
        return this.funds >= this.target;
    }

    public long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public double getTarget() {
        return this.target;
    }
    public void setTarget(double target) {
        this.target = target;
    }

    public double getFunds() {
        return this.funds;
    }

    public double getMarketingBudget() {
        return this.marketingBudget;
    }
    public void setMarketingBudget(double budget) {
        this.marketingBudget = budget;
    }
}