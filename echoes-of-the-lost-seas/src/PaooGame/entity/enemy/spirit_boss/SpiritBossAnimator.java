package PaooGame.entity.enemy.spirit_boss;

import PaooGame.graphics.Assets;

import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei SpiritBossAnimator in arhitectura jocului
 */
public class SpiritBossAnimator {
    private static final int APPEAR_FRAME_DELAY = 5;
    private static final int IDLE_FRAME_DELAY = 8;
    private static final int WALK_FRAME_DELAY = 8;
    private static final int HIT_FRAME_DELAY = 6;
    private static final int DIE_FRAME_DELAY = 8;

    private SpiritBossState state;

    private int frameIndex;
    private int frameTimer;

    private boolean finished;
    private boolean lastFacingRight;

    public SpiritBossAnimator() {
        this.state = SpiritBossState.APPEAR;
        this.frameIndex = 0;
        this.frameTimer = 0;
        this.finished = false;
        this.lastFacingRight = false;
    }

    public void playAppear() {
        changeState(SpiritBossState.APPEAR);
    }

    public void playDespawn() {
        changeState(SpiritBossState.DESPAWN);

        BufferedImage[] animation = Assets.finalBossAppear;

        if (animation == null || animation.length == 0) {
            finished = true;
            frameIndex = 0;
            return;
        }

        frameIndex = animation.length - 1;
        frameTimer = 0;
        finished = false;
    }

    public void playIdle(boolean facingRight) {
        lastFacingRight = facingRight;
        changeState(SpiritBossState.IDLE);
    }

    public void playWalk(boolean facingRight) {
        lastFacingRight = facingRight;

        if (state == SpiritBossState.WALK) {
            return;
        }

        changeState(SpiritBossState.WALK);
    }

    public void playHit(boolean facingRight) {
        lastFacingRight = facingRight;
        changeState(SpiritBossState.HIT);
    }

    public void playDie() {
        changeState(SpiritBossState.DIE);
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param facingRight valoarea folosita de metoda in logica descrisa
     */
    public void update(boolean facingRight) {
        lastFacingRight = facingRight;

        BufferedImage[] animation = getAnimation();

        if (animation == null || animation.length == 0) {
            finished = true;
            return;
        }

        int frameDelay = getFrameDelay();

        frameTimer++;

        if (frameTimer < frameDelay) {
            return;
        }

        frameTimer = 0;

        if (state == SpiritBossState.DESPAWN) {
            updateReverseAnimation();
        } else {
            updateForwardAnimation(animation);
        }
    }

    private void updateForwardAnimation(BufferedImage[] animation) {
        frameIndex++;

        if (frameIndex >= animation.length) {
            if (isLoopingState()) {
                frameIndex = 0;
                finished = false;
            } else {
                frameIndex = animation.length - 1;
                finished = true;
            }
        }
    }

    private void updateReverseAnimation() {
        frameIndex--;

        if (frameIndex < 0) {
            frameIndex = 0;
            finished = true;
        }
    }

    public BufferedImage getCurrentFrame() {
        BufferedImage[] animation = getAnimation();

        if (animation == null || animation.length == 0) {
            return null;
        }

        int safeIndex = Math.max(0, Math.min(frameIndex, animation.length - 1));
        return animation[safeIndex];
    }

    public boolean shouldFlipCurrentFrame(boolean facingRight) {
        return state == SpiritBossState.HIT && !facingRight;
    }

    public boolean isHitPlaying() {
        return state == SpiritBossState.HIT && !finished;
    }

    public boolean isFinished() {
        return finished;
    }

    public SpiritBossState getState() {
        return state;
    }

    private void changeState(SpiritBossState newState) {
        if (newState == null) {
            return;
        }

        if (state == newState) {
            return;
        }

        state = newState;
        frameIndex = 0;
        frameTimer = 0;
        finished = false;
    }

    private boolean isLoopingState() {
        return state == SpiritBossState.IDLE || state == SpiritBossState.WALK;
    }

    private int getFrameDelay() {
        switch (state) {
            case APPEAR:
                return APPEAR_FRAME_DELAY;

            case DESPAWN:
                return APPEAR_FRAME_DELAY;

            case IDLE:
                return IDLE_FRAME_DELAY;

            case WALK:
                return WALK_FRAME_DELAY;

            case HIT:
                return HIT_FRAME_DELAY;

            case DIE:
                return DIE_FRAME_DELAY;

            default:
                return IDLE_FRAME_DELAY;
        }
    }

    private BufferedImage[] getAnimation() {
        switch (state) {
            case APPEAR:
            case DESPAWN:
                return Assets.finalBossAppear;

            case IDLE:
                return Assets.finalBossIdle;

            case WALK:
                if (lastFacingRight) {
                    return Assets.finalBossWalkRight;
                }

                return Assets.finalBossWalkLeft;

            case HIT:
                return Assets.finalBossHit;

            case DIE:
                return Assets.finalBossDie;

            default:
                return Assets.finalBossIdle;
        }
    }
}