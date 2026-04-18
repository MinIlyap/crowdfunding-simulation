package ru.rsreu.crowdfundingsimulation.projectlogger;

import java.io.IOException;
import java.util.logging.*;

public class ProjectLogger {
    public static final Logger logger = ProjectLogger.configureLogger();

    private static Logger configureLogger() {
        ProjectLogger.setLogRecordFormat();
        var logger = Logger.getLogger("ru.rsreu.crowdfundingsimulation");
        logger.setLevel(Level.INFO);
        logger.setUseParentHandlers(false);
        Handler handler = ProjectLogger.configureConsoleHandler();
        logger.addHandler(handler);
        return logger;
    }

    private static Handler configureConsoleHandler() {
        var handler = new ConsoleHandler();
        handler.setLevel(Level.INFO);
        return handler;
    }

    private static void setLogRecordFormat() {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%5$s%n");
        try {
            LogManager.getLogManager()
                    .readConfiguration();
        } catch (SecurityException | IOException e) {
            e.printStackTrace();
        }
    }
}