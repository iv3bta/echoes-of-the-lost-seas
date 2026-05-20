package PaooGame.audio;

import java.util.Random;

/**
 * @brief Fatada pentru muzica si efecte sonore, ca restul jocului sa nu depinda direct de playere
 */
public class AudioManager {
    private static final String MENU_MUSIC_PATH = "res/audio/music/menu.wav";
    private static final String LEVEL_MUSIC_PATH = "res/audio/music/level.wav";

    private static final String PLAYER_MELEE_SOUND_PATH = "res/audio/sfx/player/melee.wav";
    private static final String PLAYER_JUMP_SOUND_PATH = "res/audio/sfx/player/jump.wav";
    private static final String PLAYER_DEATH_SOUND_PATH = "res/audio/sfx/player/death.wav";
    private static final String BOSS_HIT_SOUND_PATH = "res/audio/sfx/boss/hit.wav";

    private static final String[] PLAYER_STEP_SOUND_PATHS = {
            "res/audio/sfx/player/step_1.wav",
            "res/audio/sfx/player/step_2.wav",
            "res/audio/sfx/player/step_3.wav",
            "res/audio/sfx/player/step_4.wav"
    };

    private final MusicPlayer musicPlayer;
    private final SoundEffectPlayer soundEffectPlayer;
    private final Random random;

    private boolean musicEnabled;
    private boolean soundEffectsEnabled;

    public AudioManager() {
        musicPlayer = new MusicPlayer();
        soundEffectPlayer = new SoundEffectPlayer();
        random = new Random();

        musicEnabled = true;
        soundEffectsEnabled = true;
    }

    /**
     * @brief Sincronizeaza sunetul cu contextul curent al jocului
     */
    public void playMenuMusic() {
        if (!musicEnabled) {
            return;
        }

        musicPlayer.playMusic(MENU_MUSIC_PATH);
    }

    public void playLevelMusic() {
        if (!musicEnabled) {
            return;
        }

        musicPlayer.playMusic(LEVEL_MUSIC_PATH);
    }

    public void stopMusic() {
        musicPlayer.stopMusic();
    }

    public void toggleMusic() {
        musicEnabled = !musicEnabled;

        if (!musicEnabled) {
            stopMusic();
        }
    }

    public void setMusicEnabled(boolean musicEnabled) {
        this.musicEnabled = musicEnabled;

        if (!musicEnabled) {
            stopMusic();
        }
    }

    public void setSoundEffectsEnabled(boolean soundEffectsEnabled) {
        this.soundEffectsEnabled = soundEffectsEnabled;
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void toggleSoundEffects() {
        soundEffectsEnabled = !soundEffectsEnabled;
    }

    public boolean areSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }

    public void playPlayerMeleeSound() {
        playSoundEffect(PLAYER_MELEE_SOUND_PATH);
    }

    public void playPlayerJumpSound() {
        playSoundEffect(PLAYER_JUMP_SOUND_PATH);
    }

    public void playPlayerDeathSound() {
        playSoundEffect(PLAYER_DEATH_SOUND_PATH);
    }

    public void playRandomPlayerStepSound() {
        if (!soundEffectsEnabled || PLAYER_STEP_SOUND_PATHS.length == 0) {
            return;
        }

        int index = random.nextInt(PLAYER_STEP_SOUND_PATHS.length);
        soundEffectPlayer.playSound(PLAYER_STEP_SOUND_PATHS[index]);
    }

    public void playAttackSound() {
        playPlayerMeleeSound();
    }

    public void playJumpSound() {
        playPlayerJumpSound();
    }

    public void playHitSound() {
        // Nu exista inca un fisier hurt/hit pentru player
    }

    public void playBossHitSound() {
        playSoundEffect(BOSS_HIT_SOUND_PATH);
    }

    private void playSoundEffect(String soundPath) {
        if (!soundEffectsEnabled) {
            return;
        }

        soundEffectPlayer.playSound(soundPath);
    }

    public void stopAll() {
        stopMusic();
    }
}