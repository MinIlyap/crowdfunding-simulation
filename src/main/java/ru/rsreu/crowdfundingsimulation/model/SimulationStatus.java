package ru.rsreu.crowdfundingsimulation.model;

public enum SimulationStatus {
    RUNNING("Started"),
    STOPPED("Stopped"),
    COMPLETED_SUCCESS("Completed (all campaigns are successful)"),
    COMPLETED_TIME("Completed (the limit of days has been reached)"),
    COMPLETED_NO_FUNDS("Completed (pool funds exhausted)");

    private final String description;

    SimulationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
