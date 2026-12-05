package Engine;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import racing.model.PlayerInput;


public class InputHandelar {
    public enum Controls {
        PLAYER_1(KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D),
        PLAYER_2(KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);

        private final KeyCode accelerate, brake, left, right;

        Controls(KeyCode accelerate, KeyCode brake, KeyCode left, KeyCode right) {
            this.accelerate = accelerate;
            this.brake = brake;
            this.left = left;
            this.right = right;
        }
    }

    private final Set<KeyCode> pressed = new HashSet<>();
    private final Set<KeyCode> gameKeys = EnumSet.noneOf(KeyCode.class);

    public InputHandler() {
        for (Controls c : Controls.values()) {
            gameKeys.add(c.accelerate);
            gameKeys.add(c.brake);
            gameKeys.add(c.left);
            gameKeys.add(c.right);
        }
    }

    /** Uses event FILTERS so arrow keys are not swallowed by JavaFX focus traversal. */
    public void attachTo(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (gameKeys.contains(e.getCode())) {
                pressed.add(e.getCode());
                e.consume();
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            if (gameKeys.contains(e.getCode())) {
                pressed.remove(e.getCode());
                e.consume();
            }
        });
        // Alt-tab safety: a key released while the window is unfocused would stay "stuck".
        scene.windowProperty().addListener((obs, oldWindow, window) -> {
            if (window != null) {
                window.focusedProperty().addListener((o, was, focused) -> {
                    if (!focused) pressed.clear();
                });
            }
        });
    }

    /** Copies the current key state of one player into the model's PlayerInput. */
    public void fill(PlayerInput target, Controls controls) {
        target.set(pressed.contains(controls.accelerate), pressed.contains(controls.brake),
                   pressed.contains(controls.left), pressed.contains(controls.right));
    }

    public boolean isPressed(KeyCode key) {
        return pressed.contains(key);
    }
}


