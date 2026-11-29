package nangorblast.engine;

import nangorblast.common.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateMachineTest {
    private StateMachine<GameState> machine() {
        return new StateMachine<>(GameState.class, GameState.MENU)
                .allow(GameState.MENU, GameState.PLAYING)
                .allow(GameState.PLAYING, GameState.PAUSED, GameState.WIN, GameState.LOSE)
                .allow(GameState.PAUSED, GameState.PLAYING, GameState.MENU);
    }

    @Test
    void followsAllowedTransitions() {
        StateMachine<GameState> m = machine();
        assertEquals(GameState.MENU, m.transitionTo(GameState.PLAYING));
        assertEquals(GameState.PLAYING, m.transitionTo(GameState.PAUSED));
        assertEquals(GameState.PAUSED, m.transitionTo(GameState.PLAYING));
        assertEquals(GameState.PLAYING, m.current());
    }

    @Test
    void rejectsIllegalTransitionAndKeepsState() {
        StateMachine<GameState> m = machine();
        InvalidStateTransitionException e =
                assertThrows(InvalidStateTransitionException.class, () -> m.transitionTo(GameState.PAUSED));
        assertEquals(GameState.MENU, e.getFrom());
        assertEquals(GameState.PAUSED, e.getTo());
        assertEquals(GameState.MENU, m.current());
    }

    @Test
    void canTransitionToReflectsTable() {
        StateMachine<GameState> m = machine();
        assertTrue(m.canTransitionTo(GameState.PLAYING));
        assertFalse(m.canTransitionTo(GameState.WIN));
        m.transitionTo(GameState.PLAYING);
        assertTrue(m.canTransitionTo(GameState.WIN));
        m.transitionTo(GameState.WIN);
        assertFalse(m.canTransitionTo(GameState.PLAYING)); // tidak didaftarkan di mesin ini
    }
}
