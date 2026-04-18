package ru.rsreu.crowdfundingsimulation.listener;

public interface CampaignChangeListener {
    void onCampaignsCleared();
    void onCampaignAdded(String name, double target, double marketingBudget);
    void onCampaignTargetChanged(String name, double newTarget);
    void onCampaignMarketingChanged(String name, double newMarketingBudget);
}