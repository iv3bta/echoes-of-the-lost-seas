package PaooGame.ui;

import PaooGame.input.MouseManager;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei MenuButton in arhitectura jocului
 */
public class MenuButton {
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final BufferedImage normalImage;
    private final BufferedImage pressedImage;

    private boolean hovered;
    private boolean clicked;

    public MenuButton(int x, int y, int width, int height,
                      BufferedImage normalImage, BufferedImage pressedImage) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.normalImage = normalImage;
        this.pressedImage = pressedImage;
        this.hovered = false;
        this.clicked = false;
    }

    public void update(MouseManager mouseManager, boolean singleClick) {
        if (mouseManager == null) {
            hovered = false;
            clicked = false;
            return;
        }

        int mouseX = mouseManager.getMouseX();
        int mouseY = mouseManager.getMouseY();

        hovered = mouseX >= x &&
                  mouseX <= x + width &&
                  mouseY >= y &&
                  mouseY <= y + height;

        clicked = hovered && singleClick;
    }

    public void draw(Graphics g) {
        if (g == null) {
            return;
        }

        BufferedImage imageToDraw = hovered ? pressedImage : normalImage;

        if (imageToDraw != null) {
            g.drawImage(imageToDraw, x, y, width, height, null);
        }
    }

    public boolean isClicked() {
        return clicked;
    }

    public int getX() {
    return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isHovered() {
        return hovered;
    }
}