package ru.rsreu.crowdfundingsimulation.model;

import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

public class InvestmentPool {
    private static final double MIN_REPLENISH = 1_000.0;
    private static final double MAX_REPLENISH_RANGE = 10_000.0;

    private double funds;
    private double interestIndex;
    private final ReentrantLock lock = new ReentrantLock();

    public InvestmentPool(double funds, double interest) {
        this.funds = funds;
        this.interestIndex = interest;
    }

    public double allocateToCampaign(double marketingBudget, double totalMarketing) {
        this.lock.lock();
        try {
            double share = getShare(marketingBudget, totalMarketing);
            double allocation = getAllocation(share);

            this.funds -= allocation;

            return allocation;
        } finally {
            this.lock.unlock();
        }
    }

    private double getShare(double marketingBudget, double totalMarketing) {
        double share = 0;
        if ((totalMarketing > 0)) {
            share = marketingBudget / totalMarketing;
        }

        return share;
    }

    private double getAllocation(double share) {
        double maxAllocationPerStep = this.funds * 0.05;

        double allocation = this.funds * share * this.interestIndex;
        if (allocation > maxAllocationPerStep) {
            allocation = maxAllocationPerStep;
        }

        return allocation;
    }

    public void returnFunds(double amount) {
        this.lock.lock();
        try {
            this.funds += amount;
        } finally {
            this.lock.unlock();
        }
    }

    public void updateFundsByDailyReplenish() {
        this.lock.lock();
        try {
            Random rand = new Random();
            if (rand.nextDouble() < 0.45) {
                double replenish = rand.nextDouble() * MAX_REPLENISH_RANGE + MIN_REPLENISH;
                this.funds += replenish;
            }
        } finally {
            this.lock.unlock();
        }
    }

    public void updateInterest(double delta) {
        this.lock.lock();
        try {
            this.interestIndex += delta;
            if (this.interestIndex > 1) this.interestIndex = 1;
            if (this.interestIndex < 0) this.interestIndex = 0;
        } finally {
            this.lock.unlock();
        }
    }

    public double getFunds() {
        this.lock.lock();
        try {
            return this.funds;
        } finally {
            this.lock.unlock();
        }
    }

    public void setFunds(double funds) {
        this.funds = funds;
    }

    public double getInterestIndex() {
        this.lock.lock();
        try {
            return this.interestIndex;
        } finally {
            this.lock.unlock();
        }
    }

    public void setInterestIndex(double interestIndex) {
        this.interestIndex = interestIndex;
    }
}
