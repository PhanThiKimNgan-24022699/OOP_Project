package group6.oop.bomberman.util;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

public class SoundManager {
    private static SoundManager instance;

    private AudioClip explosion;
    private AudioClip pickup;
    private AudioClip levelUp;
    private MediaPlayer music;

    private SoundManager() {
        explosion = loadClip("/sounds/explosion.wav");
        pickup = loadClip("/sounds/pickup.wav");
        levelUp = loadClip("/sounds/levelup.wav");

        URL url = SoundManager.class.getResource("/sounds/music.mp3");
        if (url != null) {
            music = new MediaPlayer(new Media(url.toExternalForm()));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(0.3);
        }
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    private AudioClip loadClip(String path) {
        URL url = SoundManager.class.getResource(path);
        if (url == null) {
            System.out.println("Khong tim thay am thanh: " + path);
            return null;
        }
        return new AudioClip(url.toExternalForm());
    }

    private void play(AudioClip clip) {
        if (clip != null) {
            clip.play();
        }
    }

    public void playExplosion() { play(explosion); }
    public void playPickup() { play(pickup); }
    public void playLevelUp() { play(levelUp); }

    public void playMusic() {
        if (music != null) {
            System.out.println("Dang phat nhac nen");
            music.play();
        } else {
            System.out.println("Khong co nhac nen de phat");
        }
    }

    public void pauseMusic() {
        if (music != null) {
            music.pause();
        }
    }

    public void stopMusic() {
        if (music != null) {
            music.stop();
        }
    }
}
