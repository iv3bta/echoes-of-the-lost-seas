package PaooGame.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

/**
 * @brief Descrie rolul clasei MusicPlayer in arhitectura jocului
 */
public class MusicPlayer {
    private Clip currentClip;
    private String currentMusicPath;

    /**
     * @brief Sincronizeaza sunetul cu contextul curent al jocului
     * @param musicPath valoarea folosita de metoda in logica descrisa
     */
    public void playMusic(String musicPath) {
        if (musicPath == null || musicPath.isEmpty()) {
            return;
        }

        if (musicPath.equals(currentMusicPath) && currentClip != null && currentClip.isRunning()) {
            return;
        }

        stopMusic();

        try {
            File musicFile = new File(musicPath);

            if (!musicFile.exists()) {
                System.out.println("Nu gasesc melodia: " + musicPath);
                return;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(musicFile);

            currentClip = AudioSystem.getClip();
            currentClip.open(audioInputStream);
            currentClip.loop(Clip.LOOP_CONTINUOUSLY);
            currentClip.start();

            currentMusicPath = musicPath;
        } catch (Exception e) {
            System.out.println("Eroare la pornirea melodiei: " + musicPath);
            e.printStackTrace();
        }
    }

    /**
     * @brief Sincronizeaza sunetul cu contextul curent al jocului
     */
    public void stopMusic() {
        if (currentClip != null) {
            currentClip.stop();
            currentClip.close();
            currentClip = null;
        }

        currentMusicPath = null;
    }
}