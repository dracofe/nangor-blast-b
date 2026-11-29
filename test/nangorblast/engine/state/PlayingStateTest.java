package nangorblast.engine.state;

import nangorblast.input.InputAction;
import org.junit.jupiter.api.Test;

import java.util.List;

import static nangorblast.input.InputAction.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayingStateTest {
    @Test
    void keepsOnlyLastMovementAndAllOtherActionsInOrder() {
        List<InputAction> out = PlayingState.compress(
                List.of(MOVE_UP, MOVE_UP, PLACE_BOMB, MOVE_LEFT, MOVE_RIGHT, DETONATE));
        assertEquals(List.of(PLACE_BOMB, MOVE_RIGHT, DETONATE), out);
    }

    @Test
    void emptyStaysEmpty() {
        assertEquals(List.of(), PlayingState.compress(List.of()));
    }
}
