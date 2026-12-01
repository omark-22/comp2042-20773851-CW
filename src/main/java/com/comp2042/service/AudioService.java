package com.comp2042.service;

import com.comp2042.constant.GameConstants;
import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventType;
import com.comp2042.model.Game;
import com.comp2042.view.ResourceLoader;
import javafx.scene.media.AudioClip;

/**
 * Service responsible for playing sound effects in response to {@link GameEventListener} events
 * (Observer pattern).
 */
public class AudioService implements GameEventListener {
    private AudioClip coinClip;
    private boolean muted = false;

    /**
     * Constructs an {@code AudioService} and attempts to preload sound assets gracefully.
     */
    public AudioService() {
        try {
            String url = ResourceLoader.getResourceExternalForm(GameConstants.COIN_SOUND);
            this.coinClip = new AudioClip(url);
        } catch (Exception ignored) {
            // Audio unavailable in headless or unsupported audio environments
            this.coinClip = null;
        }
    }

    @Override
    public void onGameEvent(GameEventType eventType, Game game) {
        if (eventType == GameEventType.COIN_COLLECTED && !muted && coinClip != null) {
            coinClip.play();
        }
    }

    /**
     * Toggles audio mute state.
     *
     * @return new muted state ({@code true} if muted)
     */
    public boolean toggleMute() {
        muted = !muted;
        return muted;
    }

    /**
     * Returns whether sound effects are currently muted.
     *
     * @return {@code true} if sound effects are muted
     */
    public boolean isMuted() {
        return muted;
    }
}
