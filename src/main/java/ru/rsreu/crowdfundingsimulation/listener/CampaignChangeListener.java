package ru.rsreu.crowdfundingsimulation.listener;

public interface CampaignChangeListener {
    void onCampaignsCleared();
    void onCampaignAdded(long id, String name, double target, double marketingBudget);
    void onCampaignTargetChanged(long id, double newTarget);
    void onCampaignMarketingChanged(long id, double newMarketingBudget);
}