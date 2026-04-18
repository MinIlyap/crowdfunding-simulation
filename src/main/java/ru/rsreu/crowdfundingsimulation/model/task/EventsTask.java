package ru.rsreu.crowdfundingsimulation.model.task;

import com.prutzkow.projectlogger.ProjectLogger;
import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import ru.rsreu.crowdfundingsimulation.model.CrowdfundingModel;
import ru.rsreu.crowdfundingsimulation.model.InvestmentPool;
import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

import java.util.Random;
import java.util.logging.Logger;

public class EventsTask implements Runnable {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();
    private static final double INTEREST_DELTA_RANGE = 0.2;
    private static final long DAY_DELAY_MS = 9000;

    private final InvestmentPool pool;
    private volatile boolean running;
    private final CrowdfundingModel model;
    private final Logger logger = ProjectLogger.logger;

    public EventsTask(InvestmentPool pool, boolean running, CrowdfundingModel model) {
        this.pool = pool;
        this.running = running;
        this.model = model;
    }

    @Override
    public void run() {
        Random rand = new Random();
        while (this.running) {
            replenishPool();
            updateMarketInterest(rand);
            this.model.incrementDay();

            if (this.model.getCurrentDay() >= this.model.getSimulationDays()) {
                this.logger.info(RESOURCER.getString("simulation.stopped.by.time"));

                this.model.setSimulationStatus(SimulationStatus.COMPLETED_TIME);

                this.model.stopSimulation();
                break;
            }

            pauseDay();
        }
    }

    private void replenishPool() {
        this.pool.updateFundsByDailyReplenish();
        this.logger.info(String.format(EventsTask.RESOURCER.getString("simulation.pool.funds"),
                this.pool.getFunds()));
    }

    private void updateMarketInterest(Random rand) {
        double delta = (rand.nextDouble() - 0.5) * EventsTask.INTEREST_DELTA_RANGE;
        this.pool.updateInterest(delta);
        this.logger.info(String.format(EventsTask.RESOURCER.getString("simulation.pool.interest.rate"),
                this.pool.getInterestIndex()));
    }

    private void pauseDay() {
        try {
            Thread.sleep(EventsTask.DAY_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            this.running = false;
        }
    }
}