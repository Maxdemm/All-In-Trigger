package com.allInTrigger.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioManager {
    private static Sound pistolSound;
    private static Sound shotgunSound;
    private static Sound rifleSound;
    private static Sound minigunSound;

    private static Sound coinSound;
    private static Sound clickSound;
    private static Sound portalSound;
    private static Sound hitSound;
    private static Sound gameOverSound;
    private static Sound victorySound;

    private static Music menuMusic;
    private static Music lobbyMusic;
    private static Music currentLevelMusic;

    private static Music currentlyPlaying;

    private static boolean isLoaded = false;

    public static void load() {
        if (isLoaded) return;

        pistolSound = loadSoundSafe("sounds/shoot_pistol.wav");
        shotgunSound = loadSoundSafe("sounds/shoot_shotgun.wav");
        rifleSound = loadSoundSafe("sounds/shoot_rifle.wav");
        minigunSound = loadSoundSafe("sounds/shoot_minigun.wav");

        coinSound = loadSoundSafe("sounds/coin.wav");
        clickSound = loadSoundSafe("sounds/click-button.wav");
        portalSound = loadSoundSafe("sounds/portal.wav");
        hitSound = loadSoundSafe("sounds/hit.wav");
        gameOverSound = loadSoundSafe("sounds/gameover.wav");
        victorySound = loadSoundSafe("sounds/victory.wav");

        menuMusic = loadMusicSafe("sounds/menu.mp3", 0.4f);
        lobbyMusic = loadMusicSafe("sounds/menu-lobby.mp3", 0.4f);

        isLoaded = true;
    }

    private static Sound loadSoundSafe(String path) {
        try {
            return Gdx.audio.newSound(Gdx.files.internal(path));
        } catch (Exception e) {
            return null;
        }
    }

    private static Music loadMusicSafe(String path, float volume) {
        try {
            Music m = Gdx.audio.newMusic(Gdx.files.internal(path));
            m.setLooping(true);
            m.setVolume(volume);
            return m;
        } catch (Exception e) {
            return null;
        }
    }

    private static void switchMusic(Music newMusic) {
        if (currentlyPlaying != null && currentlyPlaying.isPlaying()) {
            currentlyPlaying.stop();
        }
        currentlyPlaying = newMusic;
        if (currentlyPlaying != null) {
            currentlyPlaying.play();
        }
    }

    public static void playMenuMusic() { switchMusic(menuMusic); }
    public static void playLobbyMusic() { switchMusic(lobbyMusic); }

    public static void playLevelMusic(int level) {
        if (currentLevelMusic != null) {
            currentLevelMusic.dispose();
            currentLevelMusic = null;
        }

        if (level <= 2) {
            currentLevelMusic = loadMusicSafe("sounds/level1.mp3", 0.25f);
        } else if (level <= 5) {
            currentLevelMusic = loadMusicSafe("sounds/level2.mp3", 0.25f);
        } else {
            currentLevelMusic = loadMusicSafe("sounds/level3.mp3", 0.25f);
        }

        if (currentLevelMusic == null) {
            currentLevelMusic = loadMusicSafe("sounds/level1.mp3", 0.25f);
        }

        switchMusic(currentLevelMusic);
    }

    public static void playShoot(String weaponType) {
        if (weaponType == null) return;
        switch (weaponType) {
            case "pistol": if (pistolSound != null) pistolSound.play(0.35f); break;
            case "shotgun": if (shotgunSound != null) shotgunSound.play(0.45f); break;
            case "rifle": if (rifleSound != null) rifleSound.play(0.3f); break;
            case "minigun": if (minigunSound != null) minigunSound.play(0.2f); break;
            default: if (pistolSound != null) pistolSound.play(0.35f); break;
        }
    }

    public static void playCoin() { if (coinSound != null) coinSound.play(0.6f); }
    public static void playClick() { if (clickSound != null) clickSound.play(0.8f); }
    public static void playPortal() { if (portalSound != null) portalSound.play(0.9f); }
    public static void playHit() { if (hitSound != null) hitSound.play(0.8f); }

    public static void playGameOver() {
        if (currentlyPlaying != null) currentlyPlaying.stop();
        if (gameOverSound != null) gameOverSound.play(0.9f);
    }

    public static void playVictory() {
        if (currentlyPlaying != null) currentlyPlaying.stop();
        if (victorySound != null) victorySound.play(1.0f);
    }

    public static void dispose() {
        if (pistolSound != null) pistolSound.dispose();
        if (shotgunSound != null) shotgunSound.dispose();
        if (rifleSound != null) rifleSound.dispose();
        if (minigunSound != null) minigunSound.dispose();
        if (coinSound != null) coinSound.dispose();
        if (clickSound != null) clickSound.dispose();
        if (portalSound != null) portalSound.dispose();
        if (hitSound != null) hitSound.dispose();
        if (gameOverSound != null) gameOverSound.dispose();
        if (victorySound != null) victorySound.dispose();

        if (menuMusic != null) menuMusic.dispose();
        if (lobbyMusic != null) lobbyMusic.dispose();
        if (currentLevelMusic != null) currentLevelMusic.dispose();
        isLoaded = false;
    }
}
