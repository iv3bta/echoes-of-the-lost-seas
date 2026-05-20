package PaooGame.window;

import javax.swing.JFrame;

import java.awt.*;
import java.awt.image.BufferedImage;

import PaooGame.graphics.ImageLoader;

/**
 * @brief Construieste fereastra Swing si canvas-ul pe care se deseneaza jocul
 */
public class GameWindow {
    private JFrame wndFrame;
    private final String wndTitle;
    private final int wndWidth;
    private final int wndHeight;

    private Canvas canvas;

    public GameWindow(String title, int width, int height) {
        this.wndTitle = title;
        this.wndWidth = width;
        this.wndHeight = height;
        this.wndFrame = null;
        this.canvas = null;
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    public void BuildGameWindow() {
        if (wndFrame != null) {
            return;
        }

        wndFrame = new JFrame(wndTitle);
        wndFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        wndFrame.setResizable(false);

        canvas = new Canvas();
        canvas.setPreferredSize(new Dimension(wndWidth, wndHeight));
        canvas.setMaximumSize(new Dimension(wndWidth, wndHeight));
        canvas.setMinimumSize(new Dimension(wndWidth, wndHeight));
        canvas.setFocusable(true);
        canvas.setBackground(Color.BLACK);

        wndFrame.add(canvas);
        wndFrame.pack();
        wndFrame.setLocationRelativeTo(null);
        wndFrame.setVisible(true);
        try {

        BufferedImage loadingBackground = ImageLoader.LoadImage(
                "res/UI/menu/BackgroundMenu.png"
        );

        Graphics g = canvas.getGraphics();

        g.drawImage(
                loadingBackground,
                0,
                0,
                wndWidth,
                wndHeight,
                null
        );

        g.setColor(new Color(0,0,0,120));
        g.fillRect(0,0,wndWidth,wndHeight);

        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(26f));

        g.drawString(
                "Loading...",
                30,
                wndHeight - 40
        );

        Toolkit.getDefaultToolkit().sync();

    } catch (Exception e) {
        e.printStackTrace();
    }

        canvas.requestFocus();
    }

    public JFrame GetWndFrame() {
        return wndFrame;
    }

    public int GetWndHeight() {
        return wndHeight;
    }

    public int GetWndWidth() {
        return wndWidth;
    }

    public Canvas GetCanvas() {
        return canvas;
    }
}