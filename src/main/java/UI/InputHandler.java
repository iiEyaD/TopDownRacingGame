package UI;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import Models.PlayerInput;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class InputHandler {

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

    // Event FILTERS so arrow keys are not swallowed by JavaFX focus traversal.
    public void attachTo(Node node) {
        node.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (gameKeys.contains(e.getCode())) {
                pressed.add(e.getCode());
                e.consume();
            }
        });
        node.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            if (gameKeys.contains(e.getCode())) {
                pressed.remove(e.getCode());
                e.consume();
            }
        });
        // If the window loses focus, release everything so no key gets stuck.
        node.sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene != null && scene.getWindow() != null) {
                scene.getWindow().focusedProperty().addListener((o, was, focused) -> {
                    if (!focused) pressed.clear();
                });
            }
        });
    }

    // Copies the current key state of one player into the model's PlayerInput.
    public void fill(PlayerInput target, Controls controls) {
        target.setAccelerate(pressed.contains(controls.accelerate));
        target.setBrake(pressed.contains(controls.brake));
        target.setLeft(pressed.contains(controls.left));
        target.setRight(pressed.contains(controls.right));
    }

    public boolean isPressed(KeyCode key) {
        return pressed.contains(key);
    }
}
