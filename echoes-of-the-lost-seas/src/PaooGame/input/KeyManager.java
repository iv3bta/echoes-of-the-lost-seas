package PaooGame.input;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * @brief Centralizeaza starea tastelor apasate intre evenimentele AWT si logica jocului
 */
public class KeyManager implements KeyListener {
    private final boolean[] keys;

    public boolean up;
    public boolean down;
    public boolean left;
    public boolean right;
    public boolean jump;
    public boolean attack;
    public boolean escape;
    public boolean enter;

    public KeyManager() {
        keys = new boolean[256];
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    public void tick() {
        up = isKeyPressed(KeyEvent.VK_W) || isKeyPressed(KeyEvent.VK_UP);
        down = isKeyPressed(KeyEvent.VK_S) || isKeyPressed(KeyEvent.VK_DOWN);
        left = isKeyPressed(KeyEvent.VK_A) || isKeyPressed(KeyEvent.VK_LEFT);
        right = isKeyPressed(KeyEvent.VK_D) || isKeyPressed(KeyEvent.VK_RIGHT);

        jump = isKeyPressed(KeyEvent.VK_W) || isKeyPressed(KeyEvent.VK_UP);
        attack = isKeyPressed(KeyEvent.VK_SPACE);
        
        escape = isKeyPressed(KeyEvent.VK_ESCAPE);
        enter = isKeyPressed(KeyEvent.VK_ENTER);

    }

    private boolean isKeyPressed(int keyCode) {
        return keyCode >= 0 && keyCode < keys.length && keys[keyCode];
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode >= 0 && keyCode < keys.length) {
            keys[keyCode] = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode >= 0 && keyCode < keys.length) {
            keys[keyCode] = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}