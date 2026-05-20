package PaooGame.entity;

import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * @brief Clasa de baza pentru obiectele care au pozitie, dimensiuni si pot fi desenate in lume
 */
public abstract class Entity {
    protected float x;
    protected float y;

    protected int width;
    protected int height;

    public Entity(float x, float y, int width, int height) {
        this.x = x;
        this.y = y;

        if (width <= 0) {
            this.width = 1;
        } else {
            this.width = width;
        }

        if (height <= 0) {
            this.height = 1;
        } else {
            this.height = height;
        }
    }

    public abstract void tick();

    public abstract void render(Graphics g);

    public Rectangle getCollisionBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public Rectangle getBounds() {
        return getCollisionBounds();
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        if (width <= 0) {
            return;
        }

        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        if (height <= 0) {
            return;
        }

        this.height = height;
    }
}