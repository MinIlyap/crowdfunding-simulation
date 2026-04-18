package ru.rsreu.crowdfundingsimulation.listener;

import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

public interface SimulationChangeListener {
    void onCurrentDayChanged(int day);
    void onSimulationStatusChanged(SimulationStatus status);
}
