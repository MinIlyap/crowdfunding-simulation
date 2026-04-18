package ru.rsreu.crowdfundingsimulation.listener;

public interface FundsChangeListener {
    void onFundsAdded(long campaignId, double amount);
    void onFundsReturned(long campaignId, double amount);
}
