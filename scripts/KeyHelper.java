import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.awt.event.InputEvent;

/** Sends a simple input event to the focused X11 window for automated client smoke tests. */
public class KeyHelper {
    public static void main(String[] args) throws Exception {
        Robot robot = new Robot();
        String action = args[0];
        switch (action) {
            case "f2" -> {
                robot.keyPress(KeyEvent.VK_F2);
                robot.keyRelease(KeyEvent.VK_F2);
            }
            case "esc" -> {
                robot.keyPress(KeyEvent.VK_ESCAPE);
                robot.keyRelease(KeyEvent.VK_ESCAPE);
            }
            case "rightclick" -> {
                robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
                robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
            }
            case "move" -> {
                robot.mouseMove(Integer.parseInt(args[1]), Integer.parseInt(args[2]));
            }
            case "lookclick" -> {
                int cx = java.awt.Toolkit.getDefaultToolkit().getScreenSize().width / 2;
                int cy = java.awt.Toolkit.getDefaultToolkit().getScreenSize().height / 2;
                int dx = Integer.parseInt(args[1]);
                int dy = Integer.parseInt(args[2]);
                for (int i = 1; i <= 10; i++) {
                    robot.mouseMove(cx + dx * i / 10, cy + dy * i / 10);
                    robot.delay(20);
                }
                robot.delay(200);
                robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
                robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
            }
            default -> throw new IllegalArgumentException(action);
        }
        robot.delay(200);
    }
}
