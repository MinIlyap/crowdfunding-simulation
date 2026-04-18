package ru.rsreu.crowdfundingsimulation.view;

public interface CampaignUpdateHandler {
    void onCampaignUpdate(String campaignName, double newTarget, double newBudget);
}
