package PaooGame.entity.enemy.yeti;

import PaooGame.graphics.Assets;

import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei YetiAnimator in arhitectura jocului
 */
public class YetiAnimator {
    private BufferedImage[] currentAnimation;
    private int animTick;
    private int animIndex;

    private static final int RUN_ANIMATION_SPEED = 10;
    private static final int CHARGE_ANIMATION_SPEED = 4;
    private static final int HURT_ANIMATION_SPEED = 8;

    public YetiAnimator() {
        currentAnimation = Assets.yetiRunRight;
        animTick = 0;
        animIndex = 0;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param facingRight valoarea folosita de metoda in logica descrisa
     * @param charging valoarea folosita de metoda in logica descrisa
     */
    public void update(boolean facingRight, boolean charging) {
        BufferedImage[] nextAnimation = getAnimation(facingRight, charging);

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

        int speed = charging ? CHARGE_ANIMATION_SPEED : RUN_ANIMATION_SPEED;

        if (animTick >= speed) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = 0;
            }
        }
    }

    public void update(boolean facingRight) {
        update(facingRight, false);
    }

    public void startHurt() {
        BufferedImage[] hurtAnimation = getHurtAnimation();

        if (hurtAnimation == null || hurtAnimation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            return;
        }

        currentAnimation = hurtAnimation;
        animIndex = 0;
        animTick = 0;
    }

    public void updateHurt() {
        BufferedImage[] hurtAnimation = getHurtAnimation();

        if (hurtAnimation == null || hurtAnimation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            return;
        }

        if (currentAnimation != hurtAnimation) {
            currentAnimation = hurtAnimation;
            animIndex = 0;
            animTick = 0;
        }

        if (animIndex >= currentAnimation.length - 1) {
            animIndex = currentAnimation.length - 1;
            animTick = 0;
            return;
        }

        animTick++;

        if (animTick >= HURT_ANIMATION_SPEED) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = currentAnimation.length - 1;
            }
        }
    }

    public boolean isHurtFinished() {
        BufferedImage[] hurtAnimation = getHurtAnimation();

        if (hurtAnimation == null || hurtAnimation.length == 0) {
            return true;
        }

        return currentAnimation == hurtAnimation && animIndex >= hurtAnimation.length - 1;
    }

    public void holdLastHurtFrame() {
        BufferedImage[] hurtAnimation = getHurtAnimation();

        if (hurtAnimation == null || hurtAnimation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            return;
        }

        currentAnimation = hurtAnimation;
        animIndex = currentAnimation.length - 1;
        animTick = 0;
    }

    public void resetToIdle(boolean facingRight) {
        BufferedImage[] runAnimation = facingRight ? Assets.yetiRunRight : Assets.yetiRunLeft;

        if (runAnimation == null || runAnimation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            return;
        }

        currentAnimation = runAnimation;
        animIndex = 0;
        animTick = 0;
    }

    private BufferedImage[] getAnimation(boolean facingRight, boolean charging) {
        if (charging) {
            return facingRight ? Assets.yetiChargeRight : Assets.yetiChargeLeft;
        }

        return facingRight ? Assets.yetiRunRight : Assets.yetiRunLeft;
    }

    private BufferedImage[] getHurtAnimation() {
        return Assets.yetiHurt;
    }

    public BufferedImage getCurrentFrame() {
        if (currentAnimation == null || currentAnimation.length == 0) {
            return null;
        }

        if (animIndex < 0) {
            animIndex = 0;
        }

        if (animIndex >= currentAnimation.length) {
            animIndex = currentAnimation.length - 1;
        }

        return currentAnimation[animIndex];
    }
}