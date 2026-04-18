package ru.rsreu.crowdfundingsimulation.data;

import java.io.Serializable;

public class CampaignData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final double target;
    private final double funds;
    private final double marketingBudget;

    public CampaignData(String name, double target, double funds, double marketingBudget) {
        this.name = name;
        this.target = target;
        this.funds = funds;
        this.marketingBudget = marketingBudget;
    }

    public String getName() { return this.name; }

    public double getTarget() { return this.target; }

    public double getFunds() { return this.funds; }

    public double getMarketingBudget() { return this.marketingBudget; }
}
