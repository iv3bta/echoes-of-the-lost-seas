package PaooGame.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.File;

/**
 * @brief Descrie rolul clasei SoundEffectPlayer in arhitectura jocului
 */
public class SoundEffectPlayer {
    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     * @param soundPath valoarea folosita de metoda in logica descrisa
     */
    public void playSound(String soundPath) {
        if (soundPath == null || soundPath.isEmpty()) {
            return;
        }

        try {
            File soundFile = new File(soundPath);

            if (!soundFile.exists()) {
                System.out.println("Nu gasesc efectul sonor: " + soundPath);
                return;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundFile);

            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();
        } catch (Exception e) {
            System.out.println("Eroare la pornirea efectului sonor: " + soundPath);
            e.printStackTrace();
        }
    }
}