package nangorblast;

import nangorblast.common.TerminalNotSupportedException;
import nangorblast.core.GameConfig;
import nangorblast.core.GameInitializer;
import nangorblast.core.SessionLogger;
import nangorblast.engine.ConcurrencyManager;
import nangorblast.engine.GameEngine;
import nangorblast.engine.GameTimer;
import nangorblast.engine.InitializerSessionFactory;
import nangorblast.input.InputHandler;
import nangorblast.input.KeySource;
import nangorblast.input.StdinKeySource;
import nangorblast.player.PlayerController;
import nangorblast.view.CLIView;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Entry point: merakit seluruh modul lalu menjalankan game (menu, game loop, input real-time). */
public class Main {
    public static void main(String[] args) throws InterruptedException {
        String configPath = args.length > 0 ? args[0] : GameConfig.DEFAULT_PATH;
        GameConfig config = GameConfig.load(configPath);
        configureLogging();

        GameInitializer initializer = new GameInitializer(config);
        SessionLogger.attach(initializer.getEventBus());

        GameEngine engine = new GameEngine(
                new InitializerSessionFactory(initializer, PlayerController::install),
                new CLIView(),
                new InputHandler(createKeySource()),
                new GameTimer(config.getTimeLimitSec()),
                new ConcurrencyManager(),
                config.getTickRateMs());

        Runtime.getRuntime().addShutdownHook(new Thread(engine::shutdown, "engine-shutdown"));
        try {
            engine.start();
        } catch (TerminalNotSupportedException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
        engine.awaitTermination();
    }

    private static KeySource createKeySource() {
        if (!System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            return new StdinKeySource();
        }
        try {
            Class<?> c = Class.forName("nangorblast.input.JLineKeySource");
            return (KeySource) c.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError e) {
            return new StdinKeySource();
        }
    }

    /** Log ke file agar tidak merusak tampilan terminal. */
    private static void configureLogging() {
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        try {
            FileHandler file = new FileHandler("nangor-blast.log", true);
            file.setFormatter(new SimpleFormatter());
            root.addHandler(file);
            root.setLevel(Level.INFO);
        } catch (IOException e) {
            root.setLevel(Level.OFF);
        }
    }
}
