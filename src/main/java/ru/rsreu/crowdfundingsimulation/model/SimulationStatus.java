package ru.rsreu.crowdfundingsimulation.model;

public enum SimulationStatus {
    RUNNING("Запущена"),
    STOPPED("Остановлена"),
    COMPLETED_SUCCESS("Завершена (все кампании успешны)"),
    COMPLETED_TIME("Завершена (достигнут лимит дней)"),
    COMPLETED_NO_FUNDS("Завершена (средства пула исчерпаны)");

    private final String description;

    SimulationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
