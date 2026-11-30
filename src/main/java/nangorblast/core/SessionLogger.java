package nangorblast.core;

import nangorblast.patterns.EventBus;
import nangorblast.patterns.GameInitializedEvent;

import java.util.logging.Logger;

public final class SessionLogger {
    private static final Logger LOG = Logger.getLogger(SessionLogger.class.getName());

    private int sessionCount;

    public static SessionLogger attach(EventBus bus) {
        SessionLogger logger = new SessionLogger();
        bus.subscribe(GameInitializedEvent.class, logger::onInitialized);
        return logger;
    }

    private synchronized void onInitialized(GameInitializedEvent event) {
        sessionCount++;
        GameContext ctx = event.getContext();
        LOG.info("Sesi " + sessionCount + (event.isRestart() ? " (restart)" : " (baru)")
                + ": player di " + ctx.getPlayer().getPosition()
                + ", " + ctx.getEnemies().size() + " enemy, " + ctx.getBlocks().size() + " block");
    }

    public synchronized int getSessionCount() {
        return sessionCount;
    }
}
