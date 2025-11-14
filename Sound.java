import javax.sound.sampled.*;
import java.io.File;
import java.net.URL;

public class Sound {
    private Clip clip;
    private URL[] soundURL = new URL[30];

    public Sound() {
        try {
            // Background music
            soundURL[0] = new File("C:\\Users\\rowen\\OneDrive\\Desktop\\sounds\\welcome to game.wav").toURI().toURL();
            // Game over
            soundURL[1] = new File("C:\\Users\\rowen\\OneDrive\\Desktop\\sounds\\game over.wav").toURI().toURL();
            // You win
            soundURL[2] = new File("C:\\Users\\rowen\\OneDrive\\Desktop\\sounds\\you win.wav").toURI().toURL();
            // Player attack
            soundURL[3] = new File("C:\\Users\\rowen\\OneDrive\\Desktop\\sounds\\attack-for mine character.wav").toURI().toURL();
            // Enemy attack
            soundURL[4] = new File("C:\\Users\\rowen\\OneDrive\\Desktop\\sounds\\attack for enemy.wav").toURI().toURL();

        } catch (Exception e) {
            System.out.println("⚠️ Error loading sound file paths!");
            e.printStackTrace();
        }
    }

    // Set the clip to the sound at index i
    public void setFile(int i) {
        try {
            if (clip != null && clip.isOpen()) clip.close(); // Close previous clip
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            clip = AudioSystem.getClip();
            clip.open(ais);
        } catch (Exception e) {
            System.out.println("⚠️ Error opening sound file!");
            e.printStackTrace();
        }
    }

    // Play once
    public void play() {
        if (clip != null) {
            if (clip.isRunning()) clip.stop(); // Stop if already playing
            clip.setFramePosition(0); // Rewind to start
            clip.start();
        }
    }

    // Loop continuously
    public void loop() {
        if (clip != null) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    // Stop playback
    public void stop() {
        if (clip != null && clip.isRunning()) clip.stop();
    }
}
