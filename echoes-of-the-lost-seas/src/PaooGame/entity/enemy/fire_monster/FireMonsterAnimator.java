package PaooGame.entity.enemy.fire_monster;

import PaooGame.graphics.Assets;

import java.awt.image.BufferedImage;

/**
 * @brief Descrie rolul clasei FireMonsterAnimator in arhitectura jocului
 */
public class FireMonsterAnimator {
    private BufferedImage[] currentAnimation;
    private int animTick;
    private int animIndex;
    private boolean finished;

    private static final int RUN_ANIMATION_SPEED = 8;
    private static final int SHOOT_ANIMATION_SPEED = 2;
    private static final int DIE_ANIMATION_SPEED = 6;

    public FireMonsterAnimator() {
        currentAnimation = Assets.fireMonsterRunRight;
        animTick = 0;
        animIndex = 0;
        finished = false;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param facingRight valoarea folosita de metoda in logica descrisa
     * @param shooting valoarea folosita de metoda in logica descrisa
     * @param dying valoarea folosita de metoda in logica descrisa
     */
    public void update(boolean facingRight, boolean shooting, boolean dying) {
        BufferedImage[] nextAnimation = getAnimation(facingRight, shooting, dying);

        if (nextAnimation == null || nextAnimation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            finished = true;
            return;
        }

        if (currentAnimation != nextAnimation) {
            currentAnimation = nextAnimation;
            animIndex = 0;
            animTick = 0;
            finished = false;
        }

        if (finished) {
            return;
        }

        animTick++;

        int speed = getAnimationSpeed(shooting, dying);

        if (animTick >= speed) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                if (shooting || dying) {
                    animIndex = currentAnimation.length - 1;
                    finished = true;
                } else {
                    animIndex = 0;
                }
            }
        }
    }

    public void update(boolean facingRight, boolean shooting) {
        update(facingRight, shooting, false);
    }

    private int getAnimationSpeed(boolean shooting, boolean dying) {
        if (dying) {
            return DIE_ANIMATION_SPEED;
        }

        if (shooting) {
            return SHOOT_ANIMATION_SPEED;
        }

        return RUN_ANIMATION_SPEED;
    }

    private BufferedImage[] getAnimation(boolean facingRight, boolean shooting, boolean dying) {
        if (dying) {
            return facingRight ? Assets.fireMonsterDieRight : Assets.fireMonsterDieLeft;
        }

        if (shooting) {
            return facingRight ? Assets.fireMonsterShootRight : Assets.fireMonsterShootLeft;
        }

        return facingRight ? Assets.fireMonsterRunRight : Assets.fireMonsterRunLeft;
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

    public boolean isFinished() {
        return finished;
    }
}