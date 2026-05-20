package PaooGame.entity.enemy;

import PaooGame.core.Game;
import PaooGame.entity.LivingEntity;
import PaooGame.tile.Tile;
import PaooGame.map.GameMap;

import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * @brief Baza comuna pentru inamici, cu logica de patrulare, coliziuni si interactiune cu jucatorul
 */
public abstract class Enemy extends LivingEntity {
    protected final Game game;

    protected boolean alive;
    protected boolean facingRight;

    protected int damageCooldown;
    protected int damageCooldownMax;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @param width latimea elementului
     * @param height inaltimea elementului
     */
    public Enemy(Game game, float x, float y, int width, int height) {
        super(x, y, width, height);

        this.game = game;

        this.alive = true;
        this.facingRight = true;

        this.damageCooldown = 0;
        this.damageCooldownMax = 45;
    }

    @Override
    public abstract void tick();

    public abstract void render(Graphics g, int cameraX);

    @Override
    public void die() {
        alive = false;
        health = 0;
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean canDealDamage() {
        return damageCooldown <= 0;
    }

    public void resetDamageCooldown() {
        damageCooldown = damageCooldownMax;
    }

    protected void updateDamageCooldown() {
        if (damageCooldown > 0) {
            damageCooldown--;
        }
    }

    protected GameMap getMap() {
        if (game == null) {
            return null;
        }

        return game.getMap();
    }

    /**
     * @brief Proceseaza datele hartii si le transforma in structuri folosite de gameplay
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    protected boolean collisionWithTile(int x, int y) {
        GameMap map = getMap();

        if (map == null) {
            return false;
        }

        int tileX = x / Tile.TILE_WIDTH;
        int tileY = y / Tile.TILE_HEIGHT;

        return map.isSolidTile(tileX, tileY);
    }

    protected void clampToMapBounds() {
        GameMap map = getMap();

        if (map == null) {
            return;
        }

        int maxX = map.getWidth() * Tile.TILE_WIDTH - width;
        int maxY = map.getHeight() * Tile.TILE_HEIGHT - height;

        if (x < 0) {
            x = 0;
        }

        if (y < 0) {
            y = 0;
        }

        if (x > maxX) {
            x = maxX;
        }

        if (y > maxY) {
            y = maxY;
            velocityY = 0;
            onGround = true;
        }
    }

    @Override
    public Rectangle getCollisionBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    @Override
    public Rectangle getBounds() {
        return getCollisionBounds();
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    public int getDamageCooldown() {
        return damageCooldown;
    }

    public void setDamageCooldown(int damageCooldown) {
        this.damageCooldown = Math.max(0, damageCooldown);
    }

    public int getDamageCooldownMax() {
        return damageCooldownMax;
    }

    public void setDamageCooldownMax(int damageCooldownMax) {
        if (damageCooldownMax < 0) {
            return;
        }

        this.damageCooldownMax = damageCooldownMax;
    }
}