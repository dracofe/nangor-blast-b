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
import nangorblast.map.MapRepository;
import nangorblast.player.PlayerController;
import nangorblast.view.CLIView;
import nangorblast.view.GameView;
import nangorblast.view.gui.SwingKeySource;
import nangorblast.view.gui.SwingView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Entry point: merakit seluruh modul lalu menjalankan game (menu, game loop, input real-time). */
public class Main {
    public static void main(String[] args) throws InterruptedException {
        List<String> arguments = new ArrayList<>(List.of(args));
        boolean instant = arguments.remove("--instant");
        boolean gui = arguments.remove("--gui");
        String configPath = arguments.isEmpty() ? GameConfig.DEFAULT_PATH : arguments.get(0);
        GameConfig config = GameConfig.load(configPath);
        if (instant) {
            config.setInstantBomb(true);
        }
        configureLogging();

        GameInitializer initializer = new GameInitializer(config);
        SessionLogger.attach(initializer.getEventBus());

        SwingKeySource windowKeys = gui ? new SwingKeySource() : null;
        GameView view = gui ? new SwingView(windowKeys) : new CLIView();
        KeySource keys = gui ? windowKeys : createKeySource();

        GameEngine engine = new GameEngine(
                new InitializerSessionFactory(initializer, PlayerController::install),
                view,
                new InputHandler(keys),
                new GameTimer(config.getTimeLimitSec()),
                new ConcurrencyManager(),
                config.getTickRateMs(),
                new MapRepository(),
                config::getMapPath,
                config::setMapPath);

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
