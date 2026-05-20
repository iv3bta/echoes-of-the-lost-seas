package PaooGame.entity.enemy;

import PaooGame.core.Game;
import PaooGame.entity.player.Player;
import PaooGame.tile.Tile;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Inamic cu deplasare automata intre limite sau pana la obstacole
 */
public class PatrolEnemy extends Enemy {
    private static final int DAMAGE_COOLDOWN_TICKS = 60;
    private static final int ANIMATION_SPEED = 8;

    private final BufferedImage[] runLeft;
    private final BufferedImage[] runRight;

    private final int drawWidth;
    private final int drawHeight;
    private final Color fallbackColor;

    private final float leftLimit;
    private final float rightLimit;

    private BufferedImage[] currentAnimation;
    private int animTick;
    private int animIndex;

    public PatrolEnemy(
            Game game,
            float x,
            float y,
            float speed,
            int health,
            float patrolDistance,
            BufferedImage[] runLeft,
            BufferedImage[] runRight,
            int drawWidth,
            int drawHeight,
            Color fallbackColor
    ) {
        super(game, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);

        this.speed = speed;

        this.maxHealth = Math.max(1, health);
        this.health = this.maxHealth;

        this.runLeft = runLeft;
        this.runRight = runRight;

        this.drawWidth = drawWidth;
        this.drawHeight = drawHeight;
        this.fallbackColor = fallbackColor;

        this.leftLimit = Math.max(0, x - patrolDistance);
        this.rightLimit = x + patrolDistance;

        this.facingRight = true;
        this.damageCooldown = 0;
        this.damageCooldownMax = DAMAGE_COOLDOWN_TICKS;

        this.currentAnimation = runRight;
        this.animTick = 0;
        this.animIndex = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    @Override
    public void tick() {
        if (!alive) {
            return;
        }

        updateDamageCooldown();

        xMove = facingRight ? speed : -speed;

        moveX();
        moveY();
        clampToMapBounds();
        checkPlayerInteraction();
        updateAnimation();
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

        if (player.isAttacking() && player.getAttackBounds().intersects(getCollisionBounds())) {
            hurt(1);
            return;
        }

        if (canDealDamage() && player.getCollisionBounds().intersects(getCollisionBounds())) {
            player.takeDamage((int) x);
            resetDamageCooldown();
        }
    }

    private void updateAnimation() {
        BufferedImage[] nextAnimation = facingRight ? runRight : runLeft;

        if (nextAnimation == null || nextAnimation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            return;
        }

        if (currentAnimation != nextAnimation) {
            currentAnimation = nextAnimation;
            animIndex = 0;
            animTick = 0;
        }

        animTick++;

        if (animTick >= ANIMATION_SPEED) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = 0;
            }
        }
    }

    private BufferedImage getCurrentFrame() {
        if (currentAnimation == null || currentAnimation.length == 0) {
            return null;
        }

        if (animIndex < 0 || animIndex >= currentAnimation.length) {
            animIndex = 0;
        }

        return currentAnimation[animIndex];
    }

    @Override
    public void hurt(int damage) {
        if (!alive) {
            return;
        }

        super.hurt(damage);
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

        BufferedImage frame = getCurrentFrame();

        if (frame != null) {
            int drawX = (int) (x - cameraX) - (drawWidth - width) / 2;
            int drawY = (int) y - (drawHeight - height);

            g.drawImage(frame, drawX, drawY, drawWidth, drawHeight, null);
            return;
        }

        if (fallbackColor != null) {
            g.setColor(fallbackColor);
        }

        g.fillRect((int) (x - cameraX), (int) y, width, height);
    }
}