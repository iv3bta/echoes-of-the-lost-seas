package PaooGame.entity.player;

import PaooGame.graphics.Assets;

import java.awt.image.BufferedImage;

/**
 * @brief Alege cadrele de animatie pentru jucator in functie de actiunea curenta
 */
public class PlayerAnimator {
    private BufferedImage[] currentAnimation;

    private int animTick;
    private int animIndex;

    private boolean slashing;
    private boolean dying;

    private static final int NORMAL_ANIMATION_SPEED = 8;
    private static final int SLASH_ANIMATION_SPEED = 5;
    private static final int DIE_ANIMATION_SPEED = 8;

    public PlayerAnimator() {
        currentAnimation = Assets.playerIdle;
        animTick = 0;
        animIndex = 0;
        slashing = false;
        dying = false;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param onGround valoarea folosita de metoda in logica descrisa
     * @param xMove valoarea folosita de metoda in logica descrisa
     * @param facingRight valoarea folosita de metoda in logica descrisa
     */
    public void update(boolean onGround, float xMove, boolean facingRight) {
        if (dying) {
            updateDieAnimation();
            return;
        }

        if (slashing) {
            updateSlashAnimation(facingRight);
            return;
        }

        BufferedImage[] nextAnimation;

        if (!onGround) {
            nextAnimation = facingRight ? Assets.playerJumpRight : Assets.playerJumpLeft;
        } else if (xMove < 0) {
            nextAnimation = Assets.playerRunLeft;
        } else if (xMove > 0) {
            nextAnimation = Assets.playerRunRight;
        } else {
            nextAnimation = Assets.playerIdle;
        }

        updateLoopAnimation(nextAnimation, NORMAL_ANIMATION_SPEED);
    }

    private void updateLoopAnimation(BufferedImage[] nextAnimation, int speed) {
        if (!setAnimation(nextAnimation)) {
            return;
        }

        animTick++;

        if (animTick >= speed) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = 0;
            }
        }
    }

    private void updateSlashAnimation(boolean facingRight) {
        BufferedImage[] slashAnimation = facingRight ? Assets.playerSlashRight : Assets.playerSlashLeft;

        if (!setAnimation(slashAnimation)) {
            slashing = false;
            return;
        }

        animTick++;

        if (animTick >= SLASH_ANIMATION_SPEED) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = 0;
                slashing = false;
            }
        }
    }

    private void updateDieAnimation() {
        if (!setAnimation(Assets.playerDie)) {
            return;
        }

        animTick++;

        if (animTick >= DIE_ANIMATION_SPEED) {
            animTick = 0;
            animIndex++;

            if (animIndex >= currentAnimation.length) {
                animIndex = currentAnimation.length - 1;
            }
        }
    }

    private boolean setAnimation(BufferedImage[] animation) {
        if (animation == null || animation.length == 0) {
            currentAnimation = null;
            animIndex = 0;
            animTick = 0;
            return false;
        }

        if (currentAnimation != animation) {
            currentAnimation = animation;
            animIndex = 0;
            animTick = 0;
        }

        return true;
    }

    public void startSlashAnimation(boolean facingRight) {
        BufferedImage[] slashAnimation = facingRight ? Assets.playerSlashRight : Assets.playerSlashLeft;

        if (slashAnimation == null || slashAnimation.length == 0) {
            return;
        }

        slashing = true;
        setAnimation(slashAnimation);
    }

    public void startDieAnimation() {
        if (Assets.playerDie == null || Assets.playerDie.length == 0) {
            return;
        }

        dying = true;
        slashing = false;
        setAnimation(Assets.playerDie);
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

    public boolean isSlashing() {
        return slashing;
    }

    public boolean isDying() {
        return dying;
    }

    public void reset() {
        currentAnimation = Assets.playerIdle;
        animTick = 0;
        animIndex = 0;
        slashing = false;
        dying = false;
    }
}