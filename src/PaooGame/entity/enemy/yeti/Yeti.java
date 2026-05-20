package PaooGame.entity.enemy.yeti;

import PaooGame.core.Game;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.player.Player;
import PaooGame.tile.Tile;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei Yeti in arhitectura jocului
 */
public class Yeti extends Enemy {
    private static final int DRAW_WIDTH = 72;
    private static final int DRAW_HEIGHT = 72;

    private static final float PATROL_DISTANCE = 120f;
    private static final int DAMAGE_COOLDOWN_TICKS = 60;

    private static final float DETECTION_RANGE = 220f;
    private static final float DETECTION_VERTICAL_RANGE = 80f;
    private static final int CHARGE_WINDUP_TICKS = 25;
    private static final int CHARGE_DURATION_TICKS = 45;
    private static final int CHARGE_COOLDOWN_TICKS = 100;
    private static final float CHARGE_SPEED = 4.5f;

    private static final int YETI_MAX_HEALTH = 4;
    private static final int REVIVE_DELAY_TICKS = 180;

    private final YetiAnimator animator;

    private final float startX;
    private final float leftLimit;
    private final float rightLimit;

    private boolean preparingCharge;
    private boolean charging;
    private boolean chargeDirectionRight;

    private boolean hurtAnimationPlaying;
    private boolean waitingToRevive;

    private int reviveTimer;

    private int chargeWindup;
    private int chargeDuration;
    private int chargeCooldown;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     */
    public Yeti(Game game, float x, float y) {
        super(game, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);

        this.animator = new YetiAnimator();

        this.startX = x;
        this.leftLimit = Math.max(0, startX - PATROL_DISTANCE);
        this.rightLimit = startX + PATROL_DISTANCE;

        this.speed = 0.8f;

        this.maxHealth = YETI_MAX_HEALTH;
        this.health = this.maxHealth;

        this.facingRight = true;
        this.alive = true;

        this.preparingCharge = false;
        this.charging = false;
        this.chargeDirectionRight = false;

        this.hurtAnimationPlaying = false;
        this.waitingToRevive = false;
        this.reviveTimer = 0;

        this.damageCooldown = 0;
        this.damageCooldownMax = DAMAGE_COOLDOWN_TICKS;

        this.chargeWindup = 0;
        this.chargeDuration = 0;
        this.chargeCooldown = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    @Override
    public void tick() {
        if (!alive) {
            return;
        }

        updateCooldowns();
        moveY();
        clampToMapBounds();

        if (hurtAnimationPlaying) {
            updateHurtAnimation();
            return;
        }

        if (waitingToRevive) {
            updateReviveWait();
            return;
        }

        checkPlayerInteraction();

        if (preparingCharge) {
            xMove = 0;
            updateChargeWindup();
            animator.update(facingRight, false);
            return;
        }

        if (charging) {
            updateCharge();
            checkPlayerInteraction();
            animator.update(facingRight, true);
            return;
        }

        updateChargeAttack();

        if (!preparingCharge && !charging) {
            xMove = facingRight ? speed : -speed;
            moveX();
        }

        animator.update(facingRight, false);
    }

    private void updateHurtAnimation() {
        xMove = 0;
        velocityY = 0;

        preparingCharge = false;
        charging = false;
        chargeWindup = 0;
        chargeDuration = 0;

        animator.updateHurt();

        if (animator.isHurtFinished()) {
            hurtAnimationPlaying = false;
            waitingToRevive = true;
            reviveTimer = REVIVE_DELAY_TICKS;

            animator.holdLastHurtFrame();
        }
    }

    private void updateReviveWait() {
        xMove = 0;
        velocityY = 0;

        preparingCharge = false;
        charging = false;
        chargeWindup = 0;
        chargeDuration = 0;

        animator.holdLastHurtFrame();

        if (reviveTimer > 0) {
            reviveTimer--;
            return;
        }

        revive();
    }

    private void revive() {
        waitingToRevive = false;
        hurtAnimationPlaying = false;

        health = maxHealth;

        damageCooldown = DAMAGE_COOLDOWN_TICKS;
        chargeCooldown = CHARGE_COOLDOWN_TICKS;

        preparingCharge = false;
        charging = false;
        chargeWindup = 0;
        chargeDuration = 0;

        xMove = 0;
        velocityY = 0;

        animator.resetToIdle(facingRight);
    }

    private void updateCooldowns() {
        updateDamageCooldown();

        if (chargeCooldown > 0) {
            chargeCooldown--;
        }
    }

    /**
     * @brief Coordoneaza o secventa de lupta unde ordinea actualizarilor este importanta
     */
    private void updateChargeAttack() {
        if (game == null) {
            return;
        }

        Player player = game.getPlayer();

        if (player == null || chargeCooldown > 0) {
            return;
        }

        Rectangle playerBounds = player.getCollisionBounds();
        Rectangle enemyBounds = getCollisionBounds();

        float playerCenterX = playerBounds.x + playerBounds.width / 2f;
        float playerCenterY = playerBounds.y + playerBounds.height / 2f;
        float enemyCenterX = enemyBounds.x + enemyBounds.width / 2f;
        float enemyCenterY = enemyBounds.y + enemyBounds.height / 2f;

        float dx = playerCenterX - enemyCenterX;
        float dy = Math.abs(playerCenterY - enemyCenterY);

        boolean playerCloseEnough = Math.abs(dx) <= DETECTION_RANGE;
        boolean playerSameHeight = dy <= DETECTION_VERTICAL_RANGE;

        if (playerCloseEnough && playerSameHeight) {
            chargeDirectionRight = dx > 0;
            facingRight = chargeDirectionRight;
            preparingCharge = true;
            chargeWindup = CHARGE_WINDUP_TICKS;
            xMove = 0;
        }
    }

    private void updateChargeWindup() {
        if (chargeWindup > 0) {
            chargeWindup--;
            return;
        }

        preparingCharge = false;
        charging = true;
        chargeDuration = CHARGE_DURATION_TICKS;
    }

    private void updateCharge() {
        if (chargeDuration <= 0) {
            stopCharge();
            return;
        }

        xMove = chargeDirectionRight ? CHARGE_SPEED : -CHARGE_SPEED;

        boolean moved = moveChargeX();

        chargeDuration--;

        if (!moved) {
            stopCharge();
        }
    }

    private boolean moveChargeX() {
        if (xMove > 0) {
            return chargeRight();
        }

        if (xMove < 0) {
            return chargeLeft();
        }

        return false;
    }

    private boolean chargeRight() {
        int futureRightX = (int) (x + xMove + width - 1);

        boolean topCollision = collisionWithTile(futureRightX, (int) y);
        boolean bottomCollision = collisionWithTile(futureRightX, (int) (y + height - 1));
        boolean noGroundAhead = !collisionWithTile(futureRightX, (int) (y + height + 1));

        if (!topCollision && !bottomCollision && !noGroundAhead) {
            x += xMove;
            return true;
        }

        return false;
    }

    private boolean chargeLeft() {
        int futureLeftX = (int) (x + xMove);

        boolean topCollision = collisionWithTile(futureLeftX, (int) y);
        boolean bottomCollision = collisionWithTile(futureLeftX, (int) (y + height - 1));
        boolean noGroundAhead = !collisionWithTile(futureLeftX, (int) (y + height + 1));

        if (!topCollision && !bottomCollision && !noGroundAhead) {
            x += xMove;
            return true;
        }

        return false;
    }

    private void stopCharge() {
        charging = false;
        chargeDuration = 0;
        chargeCooldown = CHARGE_COOLDOWN_TICKS;
        xMove = 0;
        facingRight = !chargeDirectionRight;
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

        if (player == null || hurtAnimationPlaying || waitingToRevive) {
            return;
        }

        Rectangle enemyBounds = getCollisionBounds();

        if (player.isAttacking() && player.getAttackBounds().intersects(enemyBounds)) {
            hurt(1);
            return;
        }

        if (canDealDamage() && player.getCollisionBounds().intersects(enemyBounds)) {
            player.takeDamage((int) x);
            resetDamageCooldown();
        }
    }

    @Override
    public void hurt(int damage) {
        if (!alive || hurtAnimationPlaying || waitingToRevive) {
            return;
        }

        if (damage <= 0) {
            return;
        }

        health -= damage;

        if (health <= 0) {
            startHurtState();
        }
    }

    private void startHurtState() {
        health = 0;

        hurtAnimationPlaying = true;
        waitingToRevive = false;
        reviveTimer = 0;

        preparingCharge = false;
        charging = false;
        chargeDirectionRight = false;

        chargeWindup = 0;
        chargeDuration = 0;
        chargeCooldown = CHARGE_COOLDOWN_TICKS;

        xMove = 0;
        velocityY = 0;

        animator.startHurt();
    }

    @Override
    public void die() {
        startHurtState();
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
            g.setColor(Color.WHITE);
            g.fillRect((int) (x - cameraX), (int) y, width, height);
        }
    }
}