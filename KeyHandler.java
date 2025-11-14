import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * KeyHandler class to handle keyboard input for movement, attacks, and game actions.
 */
public class KeyHandler implements KeyListener {

    // Movement keys
    public boolean wPressed = false;
    public boolean aPressed = false;
    public boolean sPressed = false;
    public boolean dPressed = false;

    // Alternate movement keys (IJKL)
    public boolean iPressed = false;
    public boolean jPressed = false;
    public boolean kPressed = false;
    public boolean lPressed = false;

    // Action keys
    public boolean spacePressed = false;  // Attack key
    public boolean enterPressed = false;  // Restart or menu

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used, but required by interface
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // WASD keys
        if (code == KeyEvent.VK_W) wPressed = true;
        if (code == KeyEvent.VK_A) aPressed = true;
        if (code == KeyEvent.VK_S) sPressed = true;
        if (code == KeyEvent.VK_D) dPressed = true;

        // IJKL keys
        if (code == KeyEvent.VK_I) iPressed = true;
        if (code == KeyEvent.VK_J) jPressed = true;
        if (code == KeyEvent.VK_K) kPressed = true;
        if (code == KeyEvent.VK_L) lPressed = true;

        // Action keys
        if (code == KeyEvent.VK_SPACE) spacePressed = true;
        if (code == KeyEvent.VK_ENTER) enterPressed = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        // WASD keys
        if (code == KeyEvent.VK_W) wPressed = false;
        if (code == KeyEvent.VK_A) aPressed = false;
        if (code == KeyEvent.VK_S) sPressed = false;
        if (code == KeyEvent.VK_D) dPressed = false;

        // IJKL keys
        if (code == KeyEvent.VK_I) iPressed = false;
        if (code == KeyEvent.VK_J) jPressed = false;
        if (code == KeyEvent.VK_K) kPressed = false;
        if (code == KeyEvent.VK_L) lPressed = false;

        // Action keys
        if (code == KeyEvent.VK_SPACE) spacePressed = false;
        if (code == KeyEvent.VK_ENTER) enterPressed = false;
    }
}
