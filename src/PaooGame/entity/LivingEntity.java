package PaooGame.entity;

/**
 * @brief Extinde entitatile cu viata, gravitatie, miscare si coliziuni
 */
public abstract class LivingEntity extends Entity {
    public static final int DEFAULT_HEALTH = 3;
    public static final float DEFAULT_SPEED = 3.0f;
    public static final int DEFAULT_WIDTH = 24;
    public static final int DEFAULT_HEIGHT = 24;

    protected int health;
    protected int maxHealth;

    protected float speed;
    protected float xMove;

    protected float velocityY;
    protected float gravity;
    protected float jumpForce;
    protected boolean onGround;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @param width latimea elementului
     * @param height inaltimea elementului
     */
    public LivingEntity(float x, float y, int width, int height) {
        super(x, y, width, height);

        this.maxHealth = DEFAULT_HEALTH;
        this.health = this.maxHealth;

        this.speed = DEFAULT_SPEED;
        this.xMove = 0;

        this.velocityY = 0;
        this.gravity = 0.5f;
        this.jumpForce = 10f;
        this.onGround = false;
    }

    public void applyGravity() {
        velocityY += gravity;
    }

    public void stopVerticalMovement() {
        velocityY = 0;
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    public void jump() {
        if (!onGround) {
            return;
        }

        velocityY = -jumpForce;
        onGround = false;
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     * @param damage valoarea folosita de metoda in logica descrisa
     */
    public void hurt(int damage) {
        if (damage <= 0 || isDead()) {
            return;
        }

        health -= damage;

        if (health <= 0) {
            health = 0;
            die();
        }
    }

    public void heal(int amount) {
        if (amount <= 0 || isDead()) {
            return;
        }

        health += amount;

        if (health > maxHealth) {
            health = maxHealth;
        }
    }

    public boolean isDead() {
        return health <= 0;
    }

    public abstract void die();

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));

        if (this.health == 0) {
            die();
        }
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        if (maxHealth <= 0) {
            return;
        }

        this.maxHealth = maxHealth;

        if (health > maxHealth) {
            health = maxHealth;
        }
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        if (speed < 0) {
            return;
        }

        this.speed = speed;
    }

    public float getXMove() {
        return xMove;
    }

    public void setXMove(float xMove) {
        this.xMove = xMove;
    }

    public float getVelocityY() {
        return velocityY;
    }

    public void setVelocityY(float velocityY) {
        this.velocityY = velocityY;
    }

    public float getGravity() {
        return gravity;
    }

    public void setGravity(float gravity) {
        if (gravity < 0) {
            return;
        }

        this.gravity = gravity;
    }

    public float getJumpForce() {
        return jumpForce;
    }

    public void setJumpForce(float jumpForce) {
        if (jumpForce < 0) {
            return;
        }

        this.jumpForce = jumpForce;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}