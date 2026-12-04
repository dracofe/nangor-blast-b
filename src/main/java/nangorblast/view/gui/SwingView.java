package nangorblast.view.gui;

import nangorblast.common.TerminalNotSupportedException;
import nangorblast.core.GameContext;
import nangorblast.view.GameView;
import nangorblast.view.MapEditorSnapshot;
import nangorblast.view.WorldView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class SwingView implements GameView {
    private final SwingKeySource keys;
    private final GamePanel panel = new GamePanel();
    private JFrame frame;

    public SwingView(SwingKeySource keys) {
        this.keys = keys;
    }

    @Override
    public void open() {
        if (GraphicsEnvironment.isHeadless()) {
            throw new TerminalNotSupportedException("GUI butuh layar grafis. Jalankan tanpa --gui.");
        }
        try {
            SwingUtilities.invokeAndWait(this::showFrame);
        } catch (InvocationTargetException e) {
            throw new TerminalNotSupportedException("Jendela GUI gagal dibuka.", e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TerminalNotSupportedException("Pembukaan GUI dibatalkan.", e);
        }
    }

    private void showFrame() {
        frame = new JFrame("Nangor Blast - Blue Resort");
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.setContentPane(panel);
        frame.setFocusTraversalKeysEnabled(false);
        frame.addKeyListener(keys);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keys.requestQuit();
            }

            @Override
            public void windowDeactivated(WindowEvent e) {
                keys.releaseAll();
            }
        });
        frame.pack();
        frame.setMinimumSize(new java.awt.Dimension(560, 480));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.startAnimation();
    }

    @Override
    public void close() {
        SwingUtilities.invokeLater(() -> {
            panel.stopAnimation();
            if (frame != null) {
                frame.dispose();
                frame = null;
            }
        });
    }

    @Override
    public void render(GameContext ctx, WorldView world) {
        panel.show(new Screen(Screen.Kind.GAME, ScreenFactory.world(ctx, world), List.of(), -1, ""));
    }

    @Override
    public void showMenu(List<String> options, int selected, String message) {
        panel.show(new Screen(Screen.Kind.MENU, null, options, selected, message));
    }

    @Override
    public void showHowToPlay(List<String> controlLines) {
        panel.show(new Screen(Screen.Kind.HELP, null, controlLines, -1, ""));
    }

    @Override
    public void showPause(GameContext ctx, WorldView world, List<String> options, int selected, String message) {
        panel.show(new Screen(Screen.Kind.PAUSE, ScreenFactory.world(ctx, world), options, selected, message));
    }

    @Override
    public void showGameOver(GameContext ctx, WorldView world, boolean win, List<String> options,
                             int selected, String message) {
        Screen.Kind kind = win ? Screen.Kind.WIN : Screen.Kind.LOSE;
        panel.show(new Screen(kind, ScreenFactory.world(ctx, world), options, selected, message));
    }

    @Override
    public void showMapSelect(List<String> options, int selected, String activeMapName, String message) {
        String combinedMessage = (message != null && !message.isEmpty())
                ? message
                : (activeMapName != null && !activeMapName.isEmpty() ? "Map aktif: " + activeMapName : "");
        panel.show(new Screen(Screen.Kind.MAP_SELECT, null, options, selected, combinedMessage));
    }

    @Override
    public void showMapMaker(MapEditorSnapshot snapshot) {
        panel.show(new Screen(Screen.Kind.MAP_MAKER, null, List.of(), -1, "", snapshot));
    }
}
