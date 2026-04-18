package ru.rsreu.crowdfundingsimulation.listener;

public interface FundsChangeListener {
    void onFundsAdded(String campaignName, double amount);
    void onFundsReturned(String campaignName, double amount);
}
