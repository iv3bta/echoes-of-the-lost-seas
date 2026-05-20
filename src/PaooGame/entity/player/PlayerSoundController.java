package PaooGame.entity.player;

import PaooGame.audio.AudioManager;

/**
 * @brief Descrie rolul clasei PlayerSoundController in arhitectura jocului
 */
public class PlayerSoundController {
    private static final int FOOTSTEP_INTERVAL_TICKS = 18;

    private final AudioManager audioManager;

    private boolean deathSoundPlayed = false;
    private int footstepTicks = 0;

    public PlayerSoundController(AudioManager audioManager) {
        this.audioManager = audioManager;
    }

    public void playJump() {
        if (audioManager != null) {
            audioManager.playPlayerJumpSound();
        }
    }

    public void playMelee() {
        if (audioManager != null) {
            audioManager.playPlayerMeleeSound();
        }
    }

    public void playDeath() {
        if (deathSoundPlayed) {
            return;
        }

        deathSoundPlayed = true;

        if (audioManager != null) {
            audioManager.playPlayerDeathSound();
        }
    }

    public void resetDeathSound() {
        deathSoundPlayed = false;
    }

    public void updateFootsteps(float xMove, boolean onGround, boolean isSlashing, boolean isDying) {
        boolean isWalking = onGround
                && Math.abs(xMove) > 0.1f
                && !isSlashing
                && !isDying;

        if (!isWalking) {
            footstepTicks = 0;
            return;
        }

        if (footstepTicks > 0) {
            footstepTicks--;
            return;
        }

        if (audioManager != null) {
            audioManager.playRandomPlayerStepSound();
        }

        footstepTicks = FOOTSTEP_INTERVAL_TICKS;
    }
}
