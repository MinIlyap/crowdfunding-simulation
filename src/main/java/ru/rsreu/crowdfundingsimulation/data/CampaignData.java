package ru.rsreu.crowdfundingsimulation.data;

import java.io.Serializable;

public class CampaignData implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private final String name;
    private final double target;
    private final double funds;
    private final double marketingBudget;

    public CampaignData(long id, String name, double target, double funds, double marketingBudget) {
        this.id = id;
        this.name = name;
        this.target = target;
        this.funds = funds;
        this.marketingBudget = marketingBudget;
    }

    public long getId() {
        return id;
    }

    public String getName() { return this.name; }

    public double getTarget() { return this.target; }

    public double getFunds() { return this.funds; }

    public double getMarketingBudget() { return this.marketingBudget; }
}
