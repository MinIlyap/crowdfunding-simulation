package ru.rsreu.crowdfundingsimulation.model;

import ru.rsreu.crowdfundingsimulation.data.SimulationConstants;
import ru.rsreu.crowdfundingsimulation.listener.PoolChangeListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

public class InvestmentPool {
    private double funds;
    private double interestIndex;
    private final ReentrantLock lock = new ReentrantLock();
    private final List<PoolChangeListener> listeners = new ArrayList<>();

    public InvestmentPool(double funds, double interest) {
        this.funds = funds;
        this.interestIndex = interest;
    }

    public void addChangeListener(PoolChangeListener listener) {
        this.listeners.add(listener);
    }

    public void removeChangeListener(PoolChangeListener listener) {
        this.listeners.remove(listener);
    }

    public void notifyCurrentState() {
        double currFunds;
        double currInterest;
        this.lock.lock();
        try {
            currFunds = this.funds;
            currInterest = this.interestIndex;
        } finally {
            this.lock.unlock();
        }
        for (PoolChangeListener l : this.listeners) {
            l.onFundsChanged(currFunds);
            l.onInterestChanged(currInterest);
        }
    }

    public double allocateToCampaign(double marketingBudget, double totalMarketing) {
        double newFunds;
        double allocation;
        this.lock.lock();
        try {
            double share = getShare(marketingBudget, totalMarketing);
            allocation = getAllocation(share);

            this.funds -= allocation;
            newFunds = this.funds;
            notifyFundsChanged(newFunds);

            return allocation;
        } finally {
            this.lock.unlock();
        }
    }

    private double getShare(double marketingBudget, double totalMarketing) {
        double share = 0;
        if (totalMarketing > 0) {
            share = marketingBudget / totalMarketing;
        }

        return share;
    }

    private double getAllocation(double share) {
        double maxAllocationPerStep = this.funds * SimulationConstants.MAX_ALLOCATION_PER_STEP_PERCENT;

        double allocation = this.funds * share * this.interestIndex;
        if (allocation > maxAllocationPerStep) {
            allocation = maxAllocationPerStep;
        }

        return allocation;
    }

    public void returnFunds(double amount) {
        double newFunds;
        this.lock.lock();
        try {
            this.funds += amount;
            newFunds = this.funds;
        } finally {
            this.lock.unlock();
        }
        notifyFundsChanged(newFunds);
    }

    public void updateFundsByDailyReplenish() {
        double newFunds;
        this.lock.lock();
        try {
            Random rand = new Random();
            if (rand.nextDouble() < SimulationConstants.PROBABILITY_REPLENISHMENT) {
                double replenish = rand.nextDouble() *
                        SimulationConstants.MAX_REPLENISH_RANGE + SimulationConstants.MIN_REPLENISH;
                this.funds += replenish;
            }
            newFunds = this.funds;
        } finally {
            this.lock.unlock();
        }
        notifyFundsChanged(newFunds);
    }

    public void updateInterest(double delta) {
        double newInterest;
        this.lock.lock();
        try {
            this.interestIndex += delta;
            if (this.interestIndex > SimulationConstants.INTEREST_INDEX_MAX_VALUE) {
                this.interestIndex = SimulationConstants.INTEREST_INDEX_MAX_VALUE;
            }
            if (this.interestIndex < SimulationConstants.INTEREST_INDEX_MIN_VALUE) {
                this.interestIndex = SimulationConstants.INTEREST_INDEX_MIN_VALUE;
            }
            newInterest = this.interestIndex;
        } finally {
            this.lock.unlock();
        }
        notifyInterestChanged(newInterest);
    }

    public double getFunds() {
        this.lock.lock();
        try {
            return this.funds;
        } finally {
            this.lock.unlock();
        }
    }

    public double getInterestIndex() {
        this.lock.lock();
        try {
            return this.interestIndex;
        } finally {
            this.lock.unlock();
        }
    }

    public void setFunds(double funds) {
        double newFunds;
        this.lock.lock();
        try {
            this.funds = funds;
            newFunds = this.funds;
        } finally {
            this.lock.unlock();
        }
        notifyFundsChanged(newFunds);
    }

    public void setInterestIndex(double interestIndex) {
        double newInterest;
        this.lock.lock();
        try {
            this.interestIndex = interestIndex;
            newInterest = this.interestIndex;
        } finally {
            this.lock.unlock();
        }
        notifyInterestChanged(newInterest);
    }

    private void notifyFundsChanged(double newFunds) {
        for (PoolChangeListener l : this.listeners) {
            l.onFundsChanged(newFunds);
        }
    }

    private void notifyInterestChanged(double newInterest) {
        for (PoolChangeListener l : this.listeners) {
            l.onInterestChanged(newInterest);
        }
    }
}
