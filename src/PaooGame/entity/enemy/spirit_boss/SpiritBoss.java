package PaooGame.entity.enemy.spirit_boss;

import PaooGame.core.Game;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.player.Player;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * @brief Boss-ul final, cu atacuri si tranzitii de stare mai complexe decat inamicii obisnuiti
 */
public class SpiritBoss extends Enemy {
    private static final int DRAW_WIDTH = 128;
    private static final int DRAW_HEIGHT = 128;

    private static final int WIDTH = 48;
    private static final int HEIGHT = 72;

    private static final int DAMAGE_COOLDOWN_TICKS = 60;
    private static final int PHASE_1_CONTACT_DAMAGE = 2;
    private static final int PHASE_2_CONTACT_DAMAGE = 1;

    private static final int ENERGY_MAX_TICKS = 30 * 60;
    private static final float MOVE_SPEED = 2.0f;

    private static final int PHASE_2_DURATION_TICKS = 30 * 60;
    private static final int PROJECTILE_WAVE_INTERVAL_TICKS = 90;
    private static final int PROJECTILES_PER_WAVE = 5;
    private static final float PROJECTILE_SPEED = 3.0f;
    private static final int PROJECTILE_SPAWN_BUFFER = 40;
    private static final int PROJECTILE_SAFE_MARGIN = 80;
    private static final int PROJECTILE_WIDTH = SpiritBossProjectile.DEFAULT_WIDTH;
    private static final int PROJECTILE_HEIGHT = SpiritBossProjectile.DEFAULT_HEIGHT;
    private static final int PROJECTILE_DAMAGE = 1;

    private static final int SPAWN_SHAKE_DURATION = 45;
    private static final int SPAWN_SHAKE_INTENSITY = 6;
    private static final int PHASE_SHAKE_DURATION = 60;
    private static final int PHASE_SHAKE_INTENSITY = 8;

    private int energyTicks;
    private int phase2TicksRemaining;
    private int projectileWaveTicks;

    private boolean appearing;
    private boolean dying;
    private boolean deathFinished;
    private boolean phase2Triggered;
    private boolean phaseTransitionDespawn;
    private boolean phaseTransitionDespawnFinished;

    private SpiritBossPhase phase;
    private ProjectileWaveDirection lastProjectileWaveDirection;

    private final Random random;
    private final List<SpiritBossProjectile> projectiles;
    private final SpiritBossAnimator animator;

    public SpiritBoss(Game game, float x, float y) {
        this(game, x, y, SpiritBossPhase.PHASE_1);
    }

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @param phase valoarea folosita de metoda in logica descrisa
     */
    public SpiritBoss(Game game, float x, float y, SpiritBossPhase phase) {
        super(game, x, y, WIDTH, HEIGHT);

        this.phase = phase;
        this.speed = MOVE_SPEED;

        this.maxHealth = 9999;
        this.health = this.maxHealth;

        this.alive = true;
        this.facingRight = false;

        this.damageCooldown = 0;
        this.damageCooldownMax = DAMAGE_COOLDOWN_TICKS;

        this.energyTicks = ENERGY_MAX_TICKS;
        this.phase2TicksRemaining = PHASE_2_DURATION_TICKS;
        this.projectileWaveTicks = PROJECTILE_WAVE_INTERVAL_TICKS;

        this.appearing = true;
        this.dying = false;
        this.deathFinished = false;
        this.phase2Triggered = false;
        this.phaseTransitionDespawn = false;
        this.phaseTransitionDespawnFinished = false;

        this.lastProjectileWaveDirection = null;
        this.random = new Random();
        this.projectiles = new ArrayList<>();

        this.animator = new SpiritBossAnimator();
        this.animator.playAppear();

        startCameraShake(SPAWN_SHAKE_DURATION, SPAWN_SHAKE_INTENSITY);

        this.xMove = 0;
        this.velocityY = 0;
        this.onGround = false;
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

        if (appearing) {
            updateAppearing();
            return;
        }

        if (phaseTransitionDespawn) {
            updatePhaseTransitionDespawn();
            return;
        }

        if (dying) {
            updateDying();
            return;
        }

        if (phase == SpiritBossPhase.PHASE_1) {
            updatePhase1();
        } else if (phase == SpiritBossPhase.PHASE_2) {
            updatePhase2();
        }
    }

    private void updateAppearing() {
        xMove = 0;
        velocityY = 0;

        animator.update(facingRight);

        if (animator.isFinished()) {
            appearing = false;
            animator.playWalk(facingRight);
        }
    }

    private void updatePhaseTransitionDespawn() {
        xMove = 0;
        velocityY = 0;

        animator.update(facingRight);

        if (animator.isFinished()) {
            finishPhaseTransitionDespawn();
        }
    }

    private void updateDying() {
        xMove = 0;
        velocityY = 0;

        animator.update(facingRight);

        if (animator.isFinished()) {
            deathFinished = true;
            alive = false;

            if (phase == SpiritBossPhase.PHASE_2) {
                System.out.println("Spirit Boss faza 2 die animation finished. Lupta este castigata.");
            } else {
                System.out.println("Spirit Boss faza 1 s-a terminat.");
            }
        }
    }

    private void updatePhase1() {
        updateEnergy();

        if (dying) {
            return;
        }

        updateMovement();
        checkPlayerInteraction();
        updateNormalAnimation();
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    private void updatePhase2() {
        xMove = 0;
        velocityY = 0;

        updateFacingToPlayer();

        if (phase2TicksRemaining > 0) {
            phase2TicksRemaining--;
        }

        updateProjectileWaves();
        updateProjectiles();
        checkPlayerInteraction();
        updateNormalAnimation();

        if (phase2TicksRemaining <= 0) {
            finishPhase2();
        }
    }

    private void updateEnergy() {
        if (energyTicks > 0) {
            energyTicks--;
            return;
        }

        startDeath();
    }

    private void updateProjectileWaves() {
        if (projectileWaveTicks > 0) {
            projectileWaveTicks--;
            return;
        }

        spawnProjectileWave();
        projectileWaveTicks = PROJECTILE_WAVE_INTERVAL_TICKS;
        startHitAnimation();
    }

    /**
     * @brief Proceseaza datele hartii si le transforma in structuri folosite de gameplay
     */
    private void spawnProjectileWave() {
        ProjectileWaveDirection direction = getRandomProjectileWaveDirection();

        if (game == null || game.getWnd() == null || game.getCamera() == null) {
            return;
        }

        int cameraX = game.getCamera().getX();
        int screenWidth = game.getWnd().GetWndWidth();
        int screenHeight = game.getWnd().GetWndHeight();

        for (int i = 0; i < PROJECTILES_PER_WAVE; i++) {
            float spawnX;
            float spawnY;
            float velocityX = 0;
            float velocityY = 0;

            switch (direction) {
                case LEFT_TO_RIGHT:
                    spawnX = cameraX - PROJECTILE_WIDTH - PROJECTILE_SPAWN_BUFFER;
                    spawnY = getEvenlySpacedPosition(
                            i,
                            PROJECTILES_PER_WAVE,
                            PROJECTILE_SAFE_MARGIN,
                            screenHeight - PROJECTILE_SAFE_MARGIN
                    );
                    velocityX = PROJECTILE_SPEED;
                    break;

                case RIGHT_TO_LEFT:
                    spawnX = cameraX + screenWidth + PROJECTILE_SPAWN_BUFFER;
                    spawnY = getEvenlySpacedPosition(
                            i,
                            PROJECTILES_PER_WAVE,
                            PROJECTILE_SAFE_MARGIN,
                            screenHeight - PROJECTILE_SAFE_MARGIN
                    );
                    velocityX = -PROJECTILE_SPEED;
                    break;

                case TOP_TO_BOTTOM:
                    spawnX = cameraX + getEvenlySpacedPosition(
                            i,
                            PROJECTILES_PER_WAVE,
                            PROJECTILE_SAFE_MARGIN,
                            screenWidth - PROJECTILE_SAFE_MARGIN
                    );
                    spawnY = -PROJECTILE_HEIGHT - PROJECTILE_SPAWN_BUFFER;
                    velocityY = PROJECTILE_SPEED;
                    break;

                case BOTTOM_TO_TOP:
                    spawnX = cameraX + getEvenlySpacedPosition(
                            i,
                            PROJECTILES_PER_WAVE,
                            PROJECTILE_SAFE_MARGIN,
                            screenWidth - PROJECTILE_SAFE_MARGIN
                    );
                    spawnY = screenHeight + PROJECTILE_SPAWN_BUFFER;
                    velocityY = -PROJECTILE_SPEED;
                    break;

                default:
                    continue;
            }

            projectiles.add(new SpiritBossProjectile(
                    game,
                    spawnX,
                    spawnY,
                    velocityX,
                    velocityY,
                    PROJECTILE_WIDTH,
                    PROJECTILE_HEIGHT,
                    PROJECTILE_DAMAGE
            ));
        }
    }

    private ProjectileWaveDirection getRandomProjectileWaveDirection() {
        ProjectileWaveDirection[] directions = ProjectileWaveDirection.values();

        if (directions.length <= 1) {
            lastProjectileWaveDirection = directions[0];
            return directions[0];
        }

        ProjectileWaveDirection direction;

        do {
            direction = directions[random.nextInt(directions.length)];
        } while (direction == lastProjectileWaveDirection);

        lastProjectileWaveDirection = direction;
        return direction;
    }

    private float getEvenlySpacedPosition(int index, int count, float min, float max) {
        if (count <= 1) {
            return (min + max) / 2.0f;
        }

        return min + index * ((max - min) / (count - 1));
    }

    private void updateProjectiles() {
        Iterator<SpiritBossProjectile> iterator = projectiles.iterator();

        while (iterator.hasNext()) {
            SpiritBossProjectile projectile = iterator.next();
            projectile.tick();

            if (!projectile.isActive()) {
                iterator.remove();
            }
        }
    }

    private void finishPhase2() {
        if (dying || deathFinished) {
            return;
        }

        projectiles.clear();
        startDeath();

        System.out.println("Spirit Boss faza 2 s-a terminat. Porneste animatia de die.");
    }

    private void updateFacingToPlayer() {
        if (game == null || game.getPlayer() == null) {
            return;
        }

        Player player = game.getPlayer();
        float playerCenterX = player.getX() + player.getWidth() / 2.0f;
        float bossCenterX = x + width / 2.0f;

        if (playerCenterX < bossCenterX) {
            facingRight = true;
        } else if (playerCenterX > bossCenterX) {
            facingRight = false;
        }
    }

    private void updateMovement() {
        if (animator.isHitPlaying()) {
            xMove = 0;
            velocityY = 0;
            return;
        }

        if (game == null || game.getPlayer() == null) {
            xMove = 0;
            velocityY = 0;
            return;
        }

        Player player = game.getPlayer();

        float dx = player.getX() - x;
        float dy = player.getY() - y;

        if (dx < 0) {
            facingRight = false;
        } else if (dx > 0) {
            facingRight = true;
        }

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0.001f) {
            xMove = 0;
            velocityY = 0;
            return;
        }

        xMove = (dx / distance) * speed;
        velocityY = (dy / distance) * speed;

        x += xMove;
        y += velocityY;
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

        Rectangle bossBounds = getCollisionBounds();

        if (canDealDamage() && player.getCollisionBounds().intersects(bossBounds)) {
            int contactDamage = phase == SpiritBossPhase.PHASE_1
                    ? PHASE_1_CONTACT_DAMAGE
                    : PHASE_2_CONTACT_DAMAGE;

            player.takeDamage((int) x, contactDamage);
            resetDamageCooldown();
            startHitAnimation();
        }
    }

    private void startHitAnimation() {
        xMove = 0;
        velocityY = 0;
        animator.playHit(facingRight);

        if (game != null && game.getAudioManager() != null) {
            game.getAudioManager().playBossHitSound();
        }
    }

    private void updateNormalAnimation() {
        if (!animator.isHitPlaying()) {
            animator.playWalk(facingRight);
        }

        animator.update(facingRight);

        if (animator.isFinished() && animator.isHitPlaying()) {
            animator.playWalk(facingRight);
        }
    }

    private void startDeath() {
        if (dying || deathFinished) {
            return;
        }

        dying = true;
        phaseTransitionDespawn = false;
        phaseTransitionDespawnFinished = false;
        appearing = false;

        xMove = 0;
        velocityY = 0;

        animator.playDie();
    }

    public boolean shouldStartPhase2() {
        if (phase != SpiritBossPhase.PHASE_1) {
            return false;
        }

        if (phase2Triggered) {
            return false;
        }

        if (energyTicks <= ENERGY_MAX_TICKS / 2) {
            phase2Triggered = true;
            return true;
        }

        return false;
    }

    public void despawnForPhaseTransition() {
        if (phase != SpiritBossPhase.PHASE_1) {
            return;
        }

        if (phaseTransitionDespawn || phaseTransitionDespawnFinished) {
            return;
        }

        projectiles.clear();

        phaseTransitionDespawn = true;
        phaseTransitionDespawnFinished = false;
        dying = false;
        appearing = false;
        deathFinished = false;

        xMove = 0;
        velocityY = 0;

        animator.playDespawn();

        startCameraShake(PHASE_SHAKE_DURATION, PHASE_SHAKE_INTENSITY);
    }

    private void finishPhaseTransitionDespawn() {
        projectiles.clear();

        phaseTransitionDespawn = false;
        phaseTransitionDespawnFinished = true;
        deathFinished = true;
        alive = false;
        dying = false;
        appearing = false;

        xMove = 0;
        velocityY = 0;

        startCameraShake(PHASE_SHAKE_DURATION, PHASE_SHAKE_INTENSITY);

        System.out.println("Spirit Boss faza 1 a terminat reverse spawn pentru tranzitia in faza 2.");
    }

    private void startCameraShake(int duration, int intensity) {
        if (game == null || game.getCamera() == null) {
            return;
        }

        game.getCamera().startShake(duration, intensity);
    }

    public boolean isPhaseTransitionDespawnFinished() {
        return phaseTransitionDespawnFinished;
    }

    @Override
    public void hurt(int damage) {
        // Spirit boss ignora damage in ambele faze
    }

    /**
     * @brief Aplica efecte asupra entitatii si pastreaza consistente starile de damage, invulnerabilitate sau moarte
     */
    @Override
    public void die() {
        if (phase == SpiritBossPhase.PHASE_1) {
            startDeath();
        } else {
            finishPhase2();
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
    @Override
    public void render(Graphics g, int cameraX) {
        if (g == null || !alive) {
            return;
        }

        for (SpiritBossProjectile projectile : projectiles) {
            projectile.render(g, cameraX);
        }

        BufferedImage frame = animator.getCurrentFrame();

        if (frame != null) {
            int drawX = (int) (x - cameraX) - (DRAW_WIDTH - width) / 2;
            int drawY = (int) y - (DRAW_HEIGHT - height);

            if (animator.shouldFlipCurrentFrame(facingRight)) {
                g.drawImage(frame, drawX + DRAW_WIDTH, drawY, -DRAW_WIDTH, DRAW_HEIGHT, null);
            } else {
                g.drawImage(frame, drawX, drawY, DRAW_WIDTH, DRAW_HEIGHT, null);
            }
        } else {
            g.setColor(Color.MAGENTA);
            g.fillRect((int) (x - cameraX), (int) y, width, height);
        }
    }

    public float getBossBarPercent() {
        if (phase == SpiritBossPhase.PHASE_2) {
            return Math.max(0f, Math.min(1f, phase2TicksRemaining / (float) PHASE_2_DURATION_TICKS));
        }

        return getEnergyPercent();
    }

    public float getEnergyPercent() {
        return Math.max(0f, Math.min(1f, energyTicks / (float) ENERGY_MAX_TICKS));
    }

    public String getBossBarName() {
        if (phase == SpiritBossPhase.PHASE_2) {
            return "Spirit Boss - Phase 2";
        }

        return "Spirit Boss - Phase 1";
    }

    public boolean isPhaseFinished() {
        return deathFinished;
    }

    public int getEnergyTicks() {
        return energyTicks;
    }

    public int getEnergyMaxTicks() {
        return ENERGY_MAX_TICKS;
    }

    public int getPhase2TicksRemaining() {
        return phase2TicksRemaining;
    }

    public int getPhase2DurationTicks() {
        return PHASE_2_DURATION_TICKS;
    }

    public SpiritBossPhase getPhase() {
        return phase;
    }

    /**
     * @brief Descrie rolul clasei SpiritBossPhase in arhitectura jocului
     */
    public enum SpiritBossPhase {
        PHASE_1,
        PHASE_2
    }

    /**
     * @brief Descrie rolul clasei ProjectileWaveDirection in arhitectura jocului
     */
    private enum ProjectileWaveDirection {
        LEFT_TO_RIGHT,
        TOP_TO_BOTTOM,
        RIGHT_TO_LEFT,
        BOTTOM_TO_TOP
    }
}