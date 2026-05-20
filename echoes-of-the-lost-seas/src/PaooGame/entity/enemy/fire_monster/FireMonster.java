package PaooGame.entity.enemy.fire_monster;

import PaooGame.core.Game;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.player.Player;
import PaooGame.tile.Tile;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Inamic care ataca la distanta folosind proiectile
 */
public class FireMonster extends Enemy {
    private static final int DRAW_WIDTH = 64;
    private static final int DRAW_HEIGHT = 64;

    private static final float PATROL_DISTANCE = 180f;
    private static final int DAMAGE_COOLDOWN_TICKS = 60;

    private static final float ATTACK_RANGE = 250f;
    private static final float ATTACK_VERTICAL_RANGE = 80f;
    private static final int FIREBALL_COOLDOWN_TICKS = 90;
    private static final int FIREBALL_WINDUP_TICKS = 26;

    private final FireMonsterAnimator animator;

    private final float startX;
    private final float leftLimit;
    private final float rightLimit;

    private final List<FireballProjectile> fireballs;

    private boolean dying;
    private boolean preparingFireball;
    private boolean fireballDirectionRight;

    private int fireballCooldown;
    private int fireballWindup;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     */
    public FireMonster(Game game, float x, float y) {
        super(game, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);

        this.animator = new FireMonsterAnimator();

        this.startX = x;
        this.leftLimit = Math.max(0, startX - PATROL_DISTANCE);
        this.rightLimit = startX + PATROL_DISTANCE;

        this.fireballs = new ArrayList<>();

        this.speed = 1.4f;

        this.maxHealth = 1;
        this.health = this.maxHealth;

        this.alive = true;
        this.dying = false;
        this.facingRight = true;
        this.preparingFireball = false;
        this.fireballDirectionRight = false;

        this.damageCooldown = 0;
        this.damageCooldownMax = DAMAGE_COOLDOWN_TICKS;

        this.fireballCooldown = 0;
        this.fireballWindup = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    @Override
    public void tick() {
        if (!alive) {
            return;
        }

        if (dying) {
            xMove = 0;
            velocityY = 0;
            preparingFireball = false;
            fireballs.clear();

            animator.update(facingRight, false, true);

            if (animator.isFinished()) {
                alive = false;
            }

            return;
        }

        updateCooldowns();
        moveY();
        clampToMapBounds();
        checkPlayerInteraction();

        if (preparingFireball) {
            xMove = 0;
            updateFireballWindup();
            updateFireballs();
            animator.update(facingRight, true, false);
            return;
        }

        updateFireballAttack();

        if (!preparingFireball) {
            xMove = facingRight ? speed : -speed;
            moveX();
            animator.update(facingRight, false, false);
        } else {
            animator.update(facingRight, true, false);
        }

        updateFireballs();
    }

    private void updateCooldowns() {
        updateDamageCooldown();

        if (fireballCooldown > 0) {
            fireballCooldown--;
        }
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

        if (player.isAttacking() && player.getAttackBounds().intersects(enemyBounds)) {
            hurt(1);
            return;
        }

        if (canDealDamage() && player.getCollisionBounds().intersects(enemyBounds)) {
            player.takeDamage((int) x);
            resetDamageCooldown();
        }
    }

    /**
     * @brief Coordoneaza o secventa de lupta unde ordinea actualizarilor este importanta
     */
    private void updateFireballAttack() {
        if (game == null) {
            return;
        }

        Player player = game.getPlayer();

        if (player == null || fireballCooldown > 0 || preparingFireball) {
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

        boolean playerCloseEnough = Math.abs(dx) <= ATTACK_RANGE;
        boolean playerSameHeight = dy <= ATTACK_VERTICAL_RANGE;

        if (playerCloseEnough && playerSameHeight) {
            fireballDirectionRight = dx > 0;
            facingRight = fireballDirectionRight;
            preparingFireball = true;
            fireballWindup = FIREBALL_WINDUP_TICKS;
            xMove = 0;
        }
    }

    private void updateFireballWindup() {
        if (fireballWindup > 0) {
            fireballWindup--;
            return;
        }

        shootFireball();

        fireballCooldown = FIREBALL_COOLDOWN_TICKS;
        preparingFireball = false;
    }

    private void shootFireball() {
        float visualTopY = y - (DRAW_HEIGHT - height);
        float fireballY = visualTopY + 24;
        float fireballX;

        if (fireballDirectionRight) {
            fireballX = x + width + 4;
        } else {
            fireballX = x - 28;
        }

        fireballs.add(new FireballProjectile(game, fireballX, fireballY, fireballDirectionRight));
    }

    private void updateFireballs() {
        Iterator<FireballProjectile> iterator = fireballs.iterator();

        while (iterator.hasNext()) {
            FireballProjectile fireball = iterator.next();

            fireball.tick();

            if (!fireball.isActive()) {
                iterator.remove();
            }
        }
    }

    @Override
    public void hurt(int damage) {
        if (!alive || dying) {
            return;
        }

        super.hurt(damage);
    }

    /**
     * @brief Aplica efecte asupra entitatii si pastreaza consistente starile de damage, invulnerabilitate sau moarte
     */
    @Override
    public void die() {
        if (dying) {
            return;
        }

        dying = true;
        preparingFireball = false;
        xMove = 0;
        velocityY = 0;
        fireballs.clear();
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
            g.setColor(Color.RED);
            g.fillRect((int) (x - cameraX), (int) y, width, height);
        }

        if (!dying) {
            for (FireballProjectile fireball : fireballs) {
                fireball.render(g, cameraX);
            }
        }
    }
}