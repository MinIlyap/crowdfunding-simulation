package ru.rsreu.crowdfundingsimulation.data;

public class SimulationConstants {
    public static final double MIN_REPLENISH = 1_000.0;
    public static final double MAX_REPLENISH_RANGE = 10_000.0;
    public static final double MAX_ALLOCATION_PER_STEP_PERCENT = 0.20;
    public static final double PROBABILITY_REPLENISHMENT = 0.45;
    public static final int INTEREST_INDEX_MAX_VALUE = 1;
    public static final int INTEREST_INDEX_MIN_VALUE = 0;

    public static final double INTEREST_DELTA_RANGE = 0.2;
    public static final long DAY_DELAY_MS = 9000;

    public static final double RETURN_PROBABILITY = 0.10;
    public static final double MIN_RETURN_PERCENT = 0.10;
    public static final double MAX_RETURN_PERCENT_RANGE = 0.30;
    public static final long STEP_DELAY_MS = 3000;

    public static final long ANALYTICS_DELAY_MS = 4500;

    public static final double INITIAL_FOUNDS = 100_000;
    public static final double INITIAL_INTEREST = 0.5;
    public static final int INITIAL_SIMULATION_DAYS = 15;
}