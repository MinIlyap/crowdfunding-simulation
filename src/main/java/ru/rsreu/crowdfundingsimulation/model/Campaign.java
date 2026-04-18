package ru.rsreu.crowdfundingsimulation.model;

import javafx.beans.property.*;

public class Campaign {
    private final String name;
    private final DoubleProperty target;
    private final DoubleProperty funds;
    private final DoubleProperty marketingBudget;

    public Campaign(String name, double target, double marketingBudget) {
        this.name = name;
        this.target = new SimpleDoubleProperty(target);
        this.marketingBudget = new SimpleDoubleProperty(marketingBudget);
        this.funds = new SimpleDoubleProperty(0);
    }

    public void addFunds(double amount) {
        this.funds.set(this.funds.get() + amount);
    }

    public double returnFunds(double amount) {
        double currentFunds = this.funds.get();
        if (amount > currentFunds) {
            amount = currentFunds;
        }
        this.funds.set(currentFunds - amount);
        return amount;
    }

    public boolean isSuccessful() {
        return this.funds.get() >= this.target.get();
    }


    public String getName() { return name; }

    public double getTarget() { return target.get(); }
    public void setTarget(double target) {
        this.target.set(target);
    }

    public double getFunds() { return funds.get(); }

    public double getMarketingBudget() { return marketingBudget.get(); }
    public void setMarketingBudget(double budget) { this.marketingBudget.set(budget); }
}