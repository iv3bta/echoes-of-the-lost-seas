package PaooGame.entity.enemy.frozen_guardian;

import PaooGame.graphics.Assets;

import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei FrozenGuardianAnimator in arhitectura jocului
 */
public class FrozenGuardianAnimator {
    private BufferedImage[] currentAnimation;
    private int animTick;
    private int animIndex;

    private static final int RUN_ANIMATION_SPEED = 8;

    public FrozenGuardianAnimator() {
        currentAnimation = Assets.frozenMonsterRunRight;
        animTick = 0;
        animIndex = 0;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param facingRight valoarea folosita de metoda in logica descrisa
     */
    public void update(boolean facingRight) {
        BufferedImage[] nextAnimation = facingRight ? Assets.frozenMonsterRunRight : Assets.frozenMonsterRunLeft;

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

        if (animTick >= RUN_ANIMATION_SPEED) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = 0;
            }
        }
    }

    public BufferedImage getCurrentFrame() {
        if (currentAnimation == null || currentAnimation.length == 0) {
            return null;
        }

        if (animIndex < 0 || animIndex >= currentAnimation.length) {
            animIndex = 0;
        }

        return currentAnimation[animIndex];
    }
}