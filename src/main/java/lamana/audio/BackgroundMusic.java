package lamana.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

public final class BackgroundMusic {
    private Clip clip;

    public void playLoop() {
        if (clip == null) {
            try {
                URL resource = BackgroundMusic.class.getResource("/assets/audio/battle_loop.wav");
                if (resource == null) {
                    System.err.println("Musik latar tidak ditemukan: /assets/audio/battle_loop.wav");
                    return;
                }
                try (AudioInputStream stream = AudioSystem.getAudioInputStream(resource)) {
                    clip = AudioSystem.getClip();
                    clip.open(stream);
                }
            } catch (Exception e) {
                System.err.println("Musik latar tidak bisa diputar: " + e.getMessage());
                return;
            }
        }

        if (!clip.isRunning()) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void pause() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public void close() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}
