package ru.rsreu.crowdfundingsimulation.model;

public class Campaign {
    private final String name;
    private double target;
    private double funds;
    private double marketingBudget;

    public Campaign(String name, double target, double marketingBudget) {
        this.name = name;
        this.target = target;
        this.marketingBudget = marketingBudget;
        this.funds = 0;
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

    public boolean isSuccessful() {
        return this.funds >= this.target;
    }


    public String getName() { return name; }

    public double getTarget() { return this.target; }
    public void setTarget(double target) {
        this.target = target;
    }

    public double getFunds() { return this.funds; }

    public double getMarketingBudget() { return this.marketingBudget; }
    public void setMarketingBudget(double budget) { this.marketingBudget = budget; }
}