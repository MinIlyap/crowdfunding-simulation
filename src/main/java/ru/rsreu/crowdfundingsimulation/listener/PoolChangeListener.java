package ru.rsreu.crowdfundingsimulation.listener;

public interface PoolChangeListener {
    void onFundsChanged(double newFunds);
    void onInterestChanged(double newInterest);
}
