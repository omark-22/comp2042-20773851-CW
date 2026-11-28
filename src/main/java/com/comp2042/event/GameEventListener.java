package com.comp2042.event;

import com.comp2042.model.Game;

/**
 * Observer interface for decoupling game logic notifications from UI and audio reactions.
 */
public interface GameEventListener {

    /**
     * Invoked when a significant game lifecycle or scoring event occurs.
     *
     * @param eventType type of event
     * @param game      current game state snapshot
     */
    void onGameEvent(GameEventType eventType, Game game);
}
