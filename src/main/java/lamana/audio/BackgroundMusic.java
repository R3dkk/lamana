package lamana.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;
import java.util.Objects;

public final class BackgroundMusic {
    private Clip clip;

    public void playLoop() {
        if (clip == null) {
            try {
                URL resource = Objects.requireNonNull(
                        BackgroundMusic.class.getResource("/assets/audio/battle_loop.wav"),
                        "Asset musik tidak ditemukan: /assets/audio/battle_loop.wav");
                try (AudioInputStream stream = AudioSystem.getAudioInputStream(resource)) {
                    clip = AudioSystem.getClip();
                    clip.open(stream);
                }
            } catch (Exception e) {
                throw new IllegalStateException("Gagal memuat musik latar.", e);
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
