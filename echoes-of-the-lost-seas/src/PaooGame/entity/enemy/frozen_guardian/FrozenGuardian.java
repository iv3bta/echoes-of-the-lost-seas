package PaooGame.entity.enemy.frozen_guardian;

import PaooGame.core.Game;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.player.Player;
import PaooGame.tile.Tile;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * @brief Inamic care aplica efecte de incetinire si controleaza o zona a nivelului
 */
public class FrozenGuardian extends Enemy {
    private static final int DRAW_WIDTH = 64;
    private static final int DRAW_HEIGHT = 64;

    private static final float PATROL_DISTANCE = 160f;
    private static final int SLOW_COOLDOWN_TICKS = 90;
    private static final int SLOW_DURATION_TICKS = 180;
    private static final float SLOW_MULTIPLIER = 0.5f;

    private final FrozenGuardianAnimator animator;

    private final float startX;
    private final float leftLimit;
    private final float rightLimit;

    private int slowCooldown;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     */
    public FrozenGuardian(Game game, float x, float y) {
        super(game, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);

        this.animator = new FrozenGuardianAnimator();

        this.startX = x;
        this.leftLimit = Math.max(0, startX - PATROL_DISTANCE);
        this.rightLimit = startX + PATROL_DISTANCE;

        this.speed = 2.0f;

        this.maxHealth = 2;
        this.health = this.maxHealth;

        this.facingRight = true;
        this.alive = true;
        this.slowCooldown = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    @Override
    public void tick() {
        if (!alive) {
            return;
        }

        if (slowCooldown > 0) {
            slowCooldown--;
        }

        xMove = facingRight ? speed : -speed;

        moveX();
        moveY();
        clampToMapBounds();
        checkPlayerInteraction();

        animator.update(facingRight);
    }

    private void moveX() {
        if (xMove > 0) {
            moveRight();
        } else if (xMove < 0) {
            moveLeft();
        }
    }

    private void moveRight() {
        int futureRightX = (int) (x + xMove + width - 1);

        boolean topCollision = collisionWithTile(futureRightX, (int) y);
        boolean bottomCollision = collisionWithTile(futureRightX, (int) (y + height - 1));
        boolean noGroundAhead = !collisionWithTile(futureRightX, (int) (y + height + 1));

        if (!topCollision && !bottomCollision && !noGroundAhead && x + xMove <= rightLimit) {
            x += xMove;
        } else {
            facingRight = false;
        }
    }

    private void moveLeft() {
        int futureLeftX = (int) (x + xMove);

        boolean topCollision = collisionWithTile(futureLeftX, (int) y);
        boolean bottomCollision = collisionWithTile(futureLeftX, (int) (y + height - 1));
        boolean noGroundAhead = !collisionWithTile(futureLeftX, (int) (y + height + 1));

        if (!topCollision && !bottomCollision && !noGroundAhead && x + xMove >= leftLimit) {
            x += xMove;
        } else {
            facingRight = true;
        }
    }

    private void moveY() {
        applyGravity();

        if (velocityY > 0) {
            moveDown();
        } else if (velocityY < 0) {
            moveUp();
        }
    }

    private void moveDown() {
        int futureBottomY = (int) (y + velocityY + height);

        boolean leftCollision = collisionWithTile((int) x, futureBottomY);
        boolean rightCollision = collisionWithTile((int) (x + width - 1), futureBottomY);

        if (!leftCollision && !rightCollision) {
            y += velocityY;
            onGround = false;
        } else {
            int tileY = futureBottomY / Tile.TILE_HEIGHT;
            y = tileY * Tile.TILE_HEIGHT - height;
            velocityY = 0;
            onGround = true;
        }
    }

    private void moveUp() {
        int futureTopY = (int) (y + velocityY);

        boolean leftCollision = collisionWithTile((int) x, futureTopY);
        boolean rightCollision = collisionWithTile((int) (x + width - 1), futureTopY);

        if (!leftCollision && !rightCollision) {
            y += velocityY;
            onGround = false;
        } else {
            int tileY = futureTopY / Tile.TILE_HEIGHT;
            y = (tileY + 1) * Tile.TILE_HEIGHT;
            velocityY = 0;
        }
    }

    @Override
    protected void clampToMapBounds() {
        super.clampToMapBounds();

        if (x <= 0) {
            facingRight = true;
        }

        if (game == null || game.getMap() == null) {
            return;
        }

        int maxX = game.getMap().getWidth() * Tile.TILE_WIDTH - width;

        if (x >= maxX) {
            facingRight = false;
        }
    }

    /**
     * @brief Proceseaza datele hartii si le transforma in structuri folosite de gameplay
     */
    private void checkPlayerInteraction() {
        if (game == null) {
            return;
        }

        Player player = game.getPlayer();

        if (player == null) {
            return;
        }

        Rectangle enemyBounds = getCollisionBounds();

        if (slowCooldown == 0 && player.getCollisionBounds().intersects(enemyBounds)) {
            player.applySlow(SLOW_DURATION_TICKS, SLOW_MULTIPLIER);
            slowCooldown = SLOW_COOLDOWN_TICKS;
        }
    }

    @Override
    public void hurt(int damage) {
        // FrozenGuardian este invulnerabil
    }

    /**
     * @brief Aplica efecte asupra entitatii si pastreaza consistente starile de damage, invulnerabilitate sau moarte
     */
    @Override
    public void die() {
        super.die();

        xMove = 0;
        velocityY = 0;
    }

    @Override
    public void render(Graphics g) {
        render(g, 0);
    }

    /**
     * @brief Deseneaza obiectul pe contextul grafic primit, folosind pozitiile si resursele curente
     * @param g contextul grafic pe care se deseneaza elementul
     * @param cameraX valoarea folosita de metoda in logica descrisa
     */
    @Override
    public void render(Graphics g, int cameraX) {
        if (g == null || !alive) {
            return;
        }

        BufferedImage frame = animator.getCurrentFrame();

        if (frame != null) {
            int drawX = (int) (x - cameraX) - (DRAW_WIDTH - width) / 2;
            int drawY = (int) y - (DRAW_HEIGHT - height);

            g.drawImage(frame, drawX, drawY, DRAW_WIDTH, DRAW_HEIGHT, null);
        } else {
            g.setColor(Color.CYAN);
            g.fillRect((int) (x - cameraX), (int) y, width, height);
        }
    }
}