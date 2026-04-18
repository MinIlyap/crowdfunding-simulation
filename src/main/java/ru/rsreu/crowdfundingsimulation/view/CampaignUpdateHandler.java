package ru.rsreu.crowdfundingsimulation.view;

public interface CampaignUpdateHandler {
    void onCampaignUpdate(long id, double newTarget, double newBudget);
}
