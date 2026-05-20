package PaooGame.entity.player;

import PaooGame.core.Game;
import PaooGame.core.GameState;
import PaooGame.entity.LivingEntity;
import PaooGame.map.GameMap;
import PaooGame.tile.Tile;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * @brief Controleaza logica jucatorului: input, coliziuni, damage, inventar, animatii si interactiuni cu nivelul
 */
public class Player extends LivingEntity {
    private static final int DRAW_WIDTH = 64;
    private static final int DRAW_HEIGHT = 64;

    private static final int REQUIRED_WOOD = 5;
    private static final int REQUIRED_ROPE = 3;

    private static final int INVULNERABILITY_TICKS = 60;
    private static final int STUN_TICKS = 18;
    private static final float KNOCKBACK_FORCE_X = 6.0f;
    private static final float KNOCKBACK_FORCE_Y = -5.0f;

    private static final float AUTO_MOVE_STOP_DISTANCE = 2.0f;

    private final Game game;
    private final PlayerAnimator animator;
    private final PlayerBoundaryHandler boundaries;
    private final PlayerInventory inventory;
    private PlayerSoundController soundController;

    private int lives;
    private float spawnX;
    private float spawnY;

    private boolean jumpPressedLastFrame;
    private boolean attackPressedLastFrame;
    private boolean facingRight;

    private int slowTicks;
    private float slowMultiplier;

    private int invulnerabilityTicks;
    private int stunTicks;
    private float knockbackX;

    private boolean autoMoving;
    private float autoMoveTargetX;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     */
    public Player(Game game, float x, float y) {
        super(x, y, LivingEntity.DEFAULT_WIDTH, LivingEntity.DEFAULT_HEIGHT);

        this.game = game;
        this.animator = new PlayerAnimator();
        this.boundaries = new PlayerBoundaryHandler(game);
        this.inventory = new PlayerInventory();
        this.soundController = new PlayerSoundController(game.getAudioManager());

        this.maxHealth = DEFAULT_HEALTH;
        this.health = this.maxHealth;

        this.lives = 3;
        this.spawnX = x;
        this.spawnY = y;

        this.jumpPressedLastFrame = false;
        this.attackPressedLastFrame = false;
        this.facingRight = true;

        this.slowTicks = 0;
        this.slowMultiplier = 1.0f;

        this.invulnerabilityTicks = 0;
        this.stunTicks = 0;
        this.knockbackX = 0;

        this.autoMoving = false;
        this.autoMoveTargetX = x;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    @Override
    public void tick() {
        if (animator.isDying()) {
            xMove = 0;
            velocityY = 0;
            soundController.updateFootsteps(xMove, onGround, animator.isSlashing(), animator.isDying());
            animator.update(onGround, xMove, facingRight);
            return;
        }

        updateDamageState();
        updateSlowEffect();

        if (stunTicks > 0) {
            xMove = knockbackX;
            knockbackX *= 0.85f;

            moveX();
            handleRampCollision();

            moveY();
            handleRampCollision();

            clampToMapBounds();

            checkSpikeDamage();
            checkFlag();

            soundController.updateFootsteps(xMove, onGround, animator.isSlashing(), animator.isDying());
            animator.update(onGround, xMove, facingRight);
            return;
        }

        if (autoMoving) {
            updateAutoMove();
        } else {
            getInput();
        }

        moveX();
        handleRampCollision();

        moveY();
        handleRampCollision();

        clampToMapBounds();

        checkCollectibles();
        checkSpikeDamage();
        checkFlag();

        soundController.updateFootsteps(xMove, onGround, animator.isSlashing(), animator.isDying());
        animator.update(onGround, xMove, facingRight);
    }

    private void updateDamageState() {
        if (invulnerabilityTicks > 0) {
            invulnerabilityTicks--;
        }

        if (stunTicks > 0) {
            stunTicks--;

            if (stunTicks == 0) {
                knockbackX = 0;
            }
        }
    }

    public void takeDamage(int damageSourceX) {
        takeDamage(damageSourceX, 1);
    }

    /**
     * @brief Aplica efecte asupra entitatii si pastreaza consistente starile de damage, invulnerabilitate sau moarte
     * @param damageSourceX pozitia pe X a sursei de damage, folosita pentru directia knockback-ului
     * @param damageAmount cantitatea de viata scazuta
     */
    public void takeDamage(int damageSourceX, int damageAmount) {
        if (animator.isDying()) {
            return;
        }

        if (invulnerabilityTicks > 0) {
            return;
        }

        int actualDamage = Math.max(1, damageAmount);
        lives -= actualDamage;

        slowTicks = 0;
        slowMultiplier = 1.0f;

        if (lives <= 0) {
            lives = 0;
            xMove = 0;
            velocityY = 0;
            knockbackX = 0;
            stunTicks = 0;
            invulnerabilityTicks = 0;
            autoMoving = false;

            soundController.playDeath();
            animator.startDieAnimation();
            game.setGameState(GameState.GAME_OVER);
            System.out.println("GAME OVER!");
            return;
        }

        invulnerabilityTicks = INVULNERABILITY_TICKS;
        stunTicks = STUN_TICKS;
        autoMoving = false;

        if (x < damageSourceX) {
            knockbackX = -KNOCKBACK_FORCE_X;
            facingRight = true;
        } else {
            knockbackX = KNOCKBACK_FORCE_X;
            facingRight = false;
        }

        velocityY = KNOCKBACK_FORCE_Y;
        onGround = false;

        System.out.println("Ai luat damage! Vieti ramase: " + lives);
    }

    private void updateSlowEffect() {
        if (slowTicks > 0) {
            slowTicks--;

            if (slowTicks <= 0) {
                slowMultiplier = 1.0f;
            }
        }
    }

    /**
     * @brief Aplica efecte asupra entitatii si pastreaza consistente starile de damage, invulnerabilitate sau moarte
     * @param durationTicks durata efectului, exprimata in tick-uri
     * @param multiplier factorul cu care este modificata viteza
     */
    public void applySlow(int durationTicks, float multiplier) {
        if (durationTicks <= 0) {
            return;
        }

        slowTicks = durationTicks;
        slowMultiplier = Math.max(0.1f, Math.min(multiplier, 1.0f));
    }

    public boolean isSlowed() {
        return slowTicks > 0;
    }

    private void getInput() {
        xMove = 0;

        float currentSpeed = speed * slowMultiplier;

        if (game.getKeyManager().left) {
            xMove = -currentSpeed;
            facingRight = false;
        }

        if (game.getKeyManager().right) {
            xMove = currentSpeed;
            facingRight = true;
        }

        boolean jumpNow = game.getKeyManager().jump;

        if (!animator.isSlashing() && jumpNow && !jumpPressedLastFrame && onGround) {
            jump();
            soundController.playJump();
        }

        jumpPressedLastFrame = jumpNow;

        boolean attackNow = game.getKeyManager().attack;

        if (attackNow && !attackPressedLastFrame && !animator.isSlashing()) {
            animator.startSlashAnimation(facingRight);
            soundController.playMelee();
        }

        attackPressedLastFrame = attackNow;
    }

    private void updateAutoMove() {
        xMove = 0;

        float currentSpeed = speed * slowMultiplier;
        float distanceToTarget = autoMoveTargetX - x;

        if (Math.abs(distanceToTarget) <= AUTO_MOVE_STOP_DISTANCE) {
            x = autoMoveTargetX;
            xMove = 0;
            autoMoving = false;
            jumpPressedLastFrame = false;
            attackPressedLastFrame = false;
            return;
        }

        if (distanceToTarget > 0) {
            xMove = currentSpeed;
            facingRight = true;
        } else {
            xMove = -currentSpeed;
            facingRight = false;
        }

        jumpPressedLastFrame = false;
        attackPressedLastFrame = false;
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

        boolean topCollision = boundaries.collisionWithSolidTile(futureRightX, (int) y);
        boolean bottomCollision = boundaries.collisionWithSolidTile(futureRightX, (int) (y + height - 1));

        if (!topCollision && !bottomCollision) {
            x += xMove;
            return;
        }

        if (bottomCollision && !boundaries.collisionWithRampTile(futureRightX, (int) (y + height - 1))) {
            PlayerBoundaryHandler.BoundaryResult result = boundaries.tryStepOntoSolidRampExit(
                    x,
                    y,
                    width,
                    height,
                    velocityY,
                    xMove,
                    facingRight,
                    futureRightX,
                    true
            );

            if (!topCollision && result.changed) {
                y = result.y;
                velocityY = result.velocityY;
                onGround = result.onGround;
                x += xMove;
                return;
            }

            int tileX = futureRightX / Tile.TILE_WIDTH;
            x = tileX * Tile.TILE_WIDTH - width;
            return;
        }

        if (boundaries.canEnterRampFromRight(x, y, width, height, futureRightX)) {
            x += xMove;
            handleRampCollision();
            return;
        }

        int tileX = futureRightX / Tile.TILE_WIDTH;
        x = tileX * Tile.TILE_WIDTH - width;
    }

    private void moveLeft() {
        int futureLeftX = (int) (x + xMove);

        boolean topCollision = boundaries.collisionWithSolidTile(futureLeftX, (int) y);
        boolean bottomCollision = boundaries.collisionWithSolidTile(futureLeftX, (int) (y + height - 1));

        if (!topCollision && !bottomCollision) {
            x += xMove;
            return;
        }

        if (bottomCollision && !boundaries.collisionWithRampTile(futureLeftX, (int) (y + height - 1))) {
            PlayerBoundaryHandler.BoundaryResult result = boundaries.tryStepOntoSolidRampExit(
                    x,
                    y,
                    width,
                    height,
                    velocityY,
                    xMove,
                    facingRight,
                    futureLeftX,
                    false
            );

            if (!topCollision && result.changed) {
                y = result.y;
                velocityY = result.velocityY;
                onGround = result.onGround;
                x += xMove;
                return;
            }

            int tileX = futureLeftX / Tile.TILE_WIDTH;
            x = (tileX + 1) * Tile.TILE_WIDTH;
            return;
        }

        if (boundaries.canEnterRampFromLeft(x, y, width, height, futureLeftX)) {
            x += xMove;
            handleRampCollision();
            return;
        }

        int tileX = futureLeftX / Tile.TILE_WIDTH;
        x = (tileX + 1) * Tile.TILE_WIDTH;
    }

    private void moveY() {
        if (onGround && velocityY >= 0 && isStandingOnGround()) {
            velocityY = 0;
            return;
        }

        applyGravity();

        if (velocityY > 0) {
            moveDown();
        } else if (velocityY < 0) {
            moveUp();
        }

        if (velocityY == 0 && isStandingOnGround()) {
            onGround = true;
        }
    }

    private void moveDown() {
        int futureBottomY = (int) (y + velocityY + height);

        boolean leftCollision = boundaries.collisionWithSolidTile((int) x, futureBottomY);
        boolean rightCollision = boundaries.collisionWithSolidTile((int) (x + width - 1), futureBottomY);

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

        boolean leftCollision = boundaries.collisionWithSolidTile((int) x, futureTopY);
        boolean rightCollision = boundaries.collisionWithSolidTile((int) (x + width - 1), futureTopY);

        if (!leftCollision && !rightCollision) {
            y += velocityY;
            onGround = false;
        } else {
            int tileY = futureTopY / Tile.TILE_HEIGHT;
            y = (tileY + 1) * Tile.TILE_HEIGHT;
            velocityY = 0;
        }
    }

    /**
     * @brief Rezolva verificari de coliziune sau limite, parte sensibila pentru deplasarea corecta in harta
     */
    private void handleRampCollision() {
        PlayerBoundaryHandler.BoundaryResult result = boundaries.snapToRamp(
                x,
                y,
                width,
                height,
                velocityY,
                xMove,
                facingRight
        );

        if (result.changed) {
            y = result.y;
            velocityY = result.velocityY;
            onGround = result.onGround;
        }
    }

    private boolean isStandingOnGround() {
        return boundaries.isStandingOnGround(
                x,
                y,
                width,
                height,
                xMove,
                facingRight
        );
    }

    private void clampToMapBounds() {
        PlayerBoundaryHandler.BoundaryResult result = boundaries.clampToMapBounds(
                x,
                y,
                width,
                height,
                velocityY
        );

        x = result.x;
        y = result.y;
        velocityY = result.velocityY;

        if (result.onGround) {
            onGround = true;
        }
    }

    private void checkCollectibles() {
        inventory.checkCollectibles(game.getMap(), x, y, width, height);
    }

    private void checkSpikeDamage() {
        GameMap map = game.getMap();

        if (map == null) {
            return;
        }

        int leftTile = (int) x / Tile.TILE_WIDTH;
        int rightTile = (int) (x + width - 1) / Tile.TILE_WIDTH;
        int topTile = (int) y / Tile.TILE_HEIGHT;
        int bottomTile = (int) (y + height - 1) / Tile.TILE_HEIGHT;

        for (int tileY = topTile; tileY <= bottomTile; tileY++) {
            for (int tileX = leftTile; tileX <= rightTile; tileX++) {
                if (map.hasSpikeAt(tileX, tileY)) {
                    die();
                    return;
                }
            }
        }
    }

    private void checkFlag() {
        GameMap map = game.getMap();

        if (map == null) {
            return;
        }

        int leftTile = (int) x / Tile.TILE_WIDTH;
        int rightTile = (int) (x + width - 1) / Tile.TILE_WIDTH;
        int topTile = (int) y / Tile.TILE_HEIGHT;
        int bottomTile = (int) (y + height - 1) / Tile.TILE_HEIGHT;

        for (int tileY = topTile; tileY <= bottomTile; tileY++) {
            for (int tileX = leftTile; tileX <= rightTile; tileX++) {
                if (map.hasFlagAt(tileX, tileY)) {
                    if (game.getCurrentLevel() == 1 && !hasAllRequiredItems()) {
                        System.out.println("Nu poti trece la nivelul 2! Colecteaza tot lemnul si toata franghia.");
                        System.out.println("Lemn: " + getWoodCount() + "/" + REQUIRED_WOOD);
                        System.out.println("Franghie: " + getRopeCount() + "/" + REQUIRED_ROPE);
                        return;
                    }

                    game.nextLevel();
                    return;
                }
            }
        }
    }

    private boolean hasAllRequiredItems() {
        return getWoodCount() >= REQUIRED_WOOD && getRopeCount() >= REQUIRED_ROPE;
    }

    /**
     * @brief Aplica efecte asupra entitatii si pastreaza consistente starile de damage, invulnerabilitate sau moarte
     */
    @Override
    public void die() {
        if (animator.isDying()) {
            return;
        }

        lives--;

        slowTicks = 0;
        slowMultiplier = 1.0f;

        invulnerabilityTicks = 0;
        stunTicks = 0;
        knockbackX = 0;
        autoMoving = false;

        if (lives > 0) {
            health = maxHealth;
            respawn();
            System.out.println("Ai pierdut o viata! Vieti ramase: " + lives);
        } else {
            lives = 0;
            health = 0;
            xMove = 0;
            velocityY = 0;
            soundController.playDeath();
            animator.startDieAnimation();
            game.setGameState(GameState.GAME_OVER);
            System.out.println("GAME OVER!");
        }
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
    public void render(Graphics g, int cameraX) {
        if (g == null) {
            return;
        }

        if (invulnerabilityTicks > 0 && (invulnerabilityTicks / 5) % 2 == 0) {
            return;
        }

        BufferedImage frame = animator.getCurrentFrame();

        if (frame != null) {
            int drawX = (int) (x - cameraX) - (DRAW_WIDTH - width) / 2;
            int drawY = (int) y - (DRAW_HEIGHT - height);

            g.drawImage(frame, drawX, drawY, DRAW_WIDTH, DRAW_HEIGHT, null);
            return;
        }

        g.setColor(Color.BLUE);
        g.fillRect((int) (x - cameraX), (int) y, width, height);
    }

    public void setSpawnPoint(float x, float y) {
        this.spawnX = x;
        this.spawnY = y;
    }

    public void respawn() {
        this.x = spawnX;
        this.y = spawnY;
        this.velocityY = 0;
        this.onGround = false;

        this.xMove = 0;
        this.slowTicks = 0;
        this.slowMultiplier = 1.0f;

        this.invulnerabilityTicks = 0;
        this.stunTicks = 0;
        this.knockbackX = 0;

        this.autoMoving = false;
        this.autoMoveTargetX = x;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = Math.max(0, lives);
    }

    private int getStartingLivesForCurrentLevel() {
        if (game != null && game.getCurrentLevel() >= 3) {
            return 5;
        }

        return 3;
    }

    public int getWoodCount() {
        return inventory.getWoodCount();
    }

    public int getRopeCount() {
        return inventory.getRopeCount();
    }

    public void setWoodCount(int woodCount) {
        inventory.setWoodCount(woodCount);
    }

    public void setRopeCount(int ropeCount) {
        inventory.setRopeCount(ropeCount);
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void resetForReplay() {
        lives = getStartingLivesForCurrentLevel();
        health = maxHealth;

        inventory.reset();

        xMove = 0;
        velocityY = 0;
        onGround = false;

        slowTicks = 0;
        slowMultiplier = 1.0f;

        invulnerabilityTicks = 0;
        stunTicks = 0;
        knockbackX = 0;

        autoMoving = false;
        autoMoveTargetX = x;

        jumpPressedLastFrame = false;
        attackPressedLastFrame = false;
        facingRight = true;

        animator.reset();
        soundController.resetDeathSound();

        respawn();
    }

    public boolean isAttacking() {
        return animator.isSlashing();
    }

    public void startAutoMoveToX(float targetX) {
        this.autoMoving = true;
        this.autoMoveTargetX = targetX;

        this.xMove = 0;
        this.jumpPressedLastFrame = false;
        this.attackPressedLastFrame = false;
    }

    public boolean isAutoMoving() {
        return autoMoving;
    }

    @Override
    public Rectangle getCollisionBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public Rectangle getAttackBounds() {
        int attackWidth = 34;
        int attackHeight = 28;
        int attackY = (int) y + 4;
        int attackX;

        if (facingRight) {
            attackX = (int) x + width;
        } else {
            attackX = (int) x - attackWidth;
        }

        return new Rectangle(attackX, attackY, attackWidth, attackHeight);
    }
}